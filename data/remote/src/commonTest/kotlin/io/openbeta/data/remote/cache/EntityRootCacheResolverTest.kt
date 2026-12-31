package io.openbeta.data.remote.cache

import com.apollographql.apollo.api.CompiledField
import com.apollographql.apollo.api.CompiledListType
import com.apollographql.apollo.api.CompiledType
import com.apollographql.apollo.api.Executable
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.exception.CacheMissException
import com.apollographql.apollo.testing.enqueueTestResponse
import com.apollographql.cache.normalized.FetchPolicy.CacheOnly
import com.apollographql.cache.normalized.api.CacheHeaders
import com.apollographql.cache.normalized.api.CacheKey
import com.apollographql.cache.normalized.api.DefaultFieldKeyGenerator
import com.apollographql.cache.normalized.api.ResolverContext
import com.apollographql.cache.normalized.fetchPolicy
import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.data.remote.AreaMediaQuery
import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.BulkAreaQuery
import io.openbeta.data.remote.ClimbImagesQuery
import io.openbeta.data.remote.fragment.BulkAreaFragment
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.remote.type.ClimbRatingSummary
import io.openbeta.data.remote.type.GraphQLFloat
import io.openbeta.data.remote.type.GraphQLString
import io.openbeta.data.remote.type.SafetyEnum
import io.openbeta.data.testfixtures.remote.areaFragment
import io.openbeta.data.testfixtures.remote.mediaFragment
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

private val ancestors = listOf("area")

private val areaMediaIds = listOf(
  "media-1",
  "media-2",
  "media-3",
)

private val bulkAreaQuery = BulkAreaQuery(
  ancestors = ancestors,
  limit = 500,
  offset = 0,
)

private val areaMediaQuery = AreaMediaQuery(
  ancestors = ancestors,
  limit = 500,
  offset = 0,
)

class EntityRootCacheResolverTest {

  private val apolloClient = testApolloClient()

  @Test
  fun downloadedAreaIsReadableById() = runTest {
    apolloClient.enqueueTestResponse(
      bulkAreaQuery,
      BulkAreaQuery.Data(
        listOf(
          BulkAreaQuery.BulkArea(
            __typename = "Area",
            uuid = "area",
            bulkAreaFragment = BulkAreaFragment(
              __typename = "Area",
              children = emptyList(),
              climbs = emptyList(),
              uuid = "area",
              areaFragment = areaFragment(uuid = "area"),
            ),
          ),
        ),
      ),
    )
    apolloClient.query(bulkAreaQuery).execute()

    val area = apolloClient.query(AreaQuery(Optional.present("area")))
      .fetchPolicy(CacheOnly)
      .execute()
      .data
      ?.area

    assertEquals("area", area?.uuid)
  }

  @Test
  fun areaMediaIsPagedFromCache() = runTest {
    downloadMedia()

    val firstPage = areaImages(
      after = null,
      numberPerPage = 2,
    )
    assertEquals(listOf("media-1", "media-2"), firstPage?.edges?.map { it.node?.id })
    assertEquals(3, firstPage?.pageInfo?.totalItems)
    assertEquals(true, firstPage?.pageInfo?.hasNextPage)

    val lastPage = areaImages(
      after = "media-2",
      numberPerPage = 2,
    )
    assertEquals(listOf("media-3"), lastPage?.edges?.map { it.node?.id })
    assertEquals(false, lastPage?.pageInfo?.hasNextPage)
  }

  @Test
  fun serverCursorContinuesPagingFromCache() = runTest {
    downloadMedia()

    val page = areaImages(
      after = "1700000000000_media-2",
      numberPerPage = 2,
    )

    assertEquals(listOf("media-3"), page?.edges?.map { it.node?.id })
    assertEquals(false, page?.pageInfo?.hasNextPage)
  }

  @Test
  fun pageOfNoMediaKeepsTotal() = runTest {
    downloadMedia()

    val page = areaImages(
      after = null,
      numberPerPage = 0,
    )

    assertEquals(emptyList(), page?.edges)
    assertEquals(3, page?.pageInfo?.totalItems)
    assertEquals(false, page?.pageInfo?.hasNextPage)
  }

  @Test
  fun unknownCursorIsACacheMiss() = runTest {
    downloadMedia()

    assertNull(
      areaImages(
        after = "missing",
        numberPerPage = 2,
      ),
    )
  }

  @Test
  fun downloadedAreaWithoutMediaHasNoImages() = runTest {
    downloadMedia(mediaIds = emptyList())

    val page = areaImages(
      after = null,
      numberPerPage = 2,
    )

    assertEquals(emptyList(), page?.edges)
    assertEquals(0, page?.pageInfo?.totalItems)
    assertEquals(false, page?.pageInfo?.hasNextPage)
  }

  @Test
  fun climbMediaIsPagedFromCache() = runTest {
    downloadMedia()

    val page = apolloClient.query(
      ClimbImagesQuery(
        uuid = Optional.present("climb"),
        after = Optional.absent(),
        numberPerPage = Optional.present(10),
      ),
    )
      .fetchPolicy(CacheOnly)
      .execute()
      .data
      ?.climb
      ?.mediaPagination
      ?.mediaConnection

    assertNotNull(page)
    assertEquals(listOf("climb-media"), page.edges.map { it.node?.id })
  }

  @Test
  fun missingSafetyIsNotACacheMiss() {
    assertNull(resolveSafety(parent = emptyMap()))
    assertEquals("R", resolveSafety(parent = mapOf("safety" to "R")))
  }

  @Test
  fun missingPolygonIsNotACacheMiss() {
    val polygon = listOf(listOf(-105.0, 40.0))

    assertNull(resolvePolygon(parent = emptyMap()))
    assertEquals(polygon, resolvePolygon(parent = mapOf("polygon" to polygon)))
  }

  @Test
  fun missingRatingIsNotACacheMiss() {
    val rating = CacheKey("Climb:id.rating")

    assertNull(resolveRating(parent = emptyMap()))
    assertEquals(rating, resolveRating(parent = mapOf("rating" to rating)))
  }

  @Test
  fun missingMediaDescriptionIsNotACacheMiss() {
    assertNull(resolveDescription(parentType = "MediaWithTags", parent = emptyMap()))
    assertEquals(
      "Topo",
      resolveDescription(parentType = "MediaWithTags", parent = mapOf("description" to "Topo")),
    )
  }

  @Test
  fun missingDescriptionOfOtherTypesIsACacheMiss() {
    assertFailsWith<CacheMissException> {
      resolveDescription(parentType = "AreaContent", parent = emptyMap())
    }
  }

  private fun resolveDescription(
    parentType: String,
    parent: Map<String, Any?>,
  ) = resolveField(
    name = "description",
    type = GraphQLString.type,
    parent = parent,
    parentType = parentType,
  )

  private fun resolveSafety(parent: Map<String, Any?>) = resolveField(
    name = "safety",
    type = SafetyEnum.type,
    parent = parent,
  )

  private fun resolvePolygon(parent: Map<String, Any?>) = resolveField(
    name = "polygon",
    type = CompiledListType(CompiledListType(GraphQLFloat.type)),
    parent = parent,
  )

  private fun resolveRating(parent: Map<String, Any?>) = resolveField(
    name = "rating",
    type = ClimbRatingSummary.type,
    parent = parent,
  )

  private fun resolveField(
    name: String,
    type: CompiledType,
    parent: Map<String, Any?>,
    parentType: String = "Climb",
  ) = EntityRootCacheResolver().resolveField(
    ResolverContext(
      field = CompiledField.Builder(
        name = name,
        type = type,
      ).build(),
      variables = Executable.Variables(emptyMap()),
      parent = parent,
      parentKey = CacheKey("$parentType:id"),
      parentType = parentType,
      cacheHeaders = CacheHeaders.NONE,
      fieldKeyGenerator = DefaultFieldKeyGenerator,
      path = emptyList(),
    ),
  )

  private suspend fun downloadMedia(mediaIds: List<String> = areaMediaIds) {
    apolloClient.enqueueTestResponse(
      areaMediaQuery,
      AreaMediaQuery.Data(
        listOf(
          AreaMediaQuery.BulkArea(
            __typename = "Area",
            uuid = "area",
            media = mediaIds.map { id ->
              AreaMediaQuery.Medium(
                __typename = "MediaWithTags",
                id = id,
                mediaFragment = mediaFragment(id = id),
              )
            },
            climbs = listOf(
              AreaMediaQuery.Climb(
                __typename = "Climb",
                uuid = "climb",
                media = listOf(
                  AreaMediaQuery.Medium1(
                    __typename = "MediaWithTags",
                    id = "climb-media",
                    mediaFragment = mediaFragment(id = "climb-media"),
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    )
    apolloClient.query(areaMediaQuery).execute()
  }

  private suspend fun areaImages(
    after: String?,
    numberPerPage: Int,
  ) = apolloClient.query(
    AreaImagesQuery(
      uuid = Optional.present("area"),
      after = Optional.presentIfNotNull(after),
      numberPerPage = Optional.present(numberPerPage),
    ),
  )
    .fetchPolicy(CacheOnly)
    .execute()
    .data
    ?.area
    ?.mediaPagination
    ?.mediaConnection
}
