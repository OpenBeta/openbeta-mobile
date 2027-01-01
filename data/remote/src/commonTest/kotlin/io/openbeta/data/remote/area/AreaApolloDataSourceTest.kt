package io.openbeta.data.remote.area

import app.cash.turbine.test
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.apollographql.cache.normalized.FetchPolicy.CacheOnly
import com.apollographql.cache.normalized.apolloStore
import com.apollographql.cache.normalized.fetchPolicy
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.get
import io.openbeta.data.remote.AreaMediaQuery
import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.BulkAreaQuery
import io.openbeta.data.remote.UpdateAreaDescriptionMutation
import io.openbeta.data.remote.UpdateAreaLocationMutation
import io.openbeta.data.remote.fragment.BulkAreaFragment
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.testfixtures.remote.areaFragment
import io.openbeta.data.testfixtures.remote.areaFragmentAggregate
import io.openbeta.data.testfixtures.remote.areaFragmentClimb
import io.openbeta.data.testfixtures.remote.areaFragmentOrganization
import io.openbeta.data.testfixtures.remote.areaQueryArea
import io.openbeta.data.testfixtures.remote.bulkAreaFragment
import io.openbeta.data.testfixtures.remote.climbFragment
import io.openbeta.data.testfixtures.remote.mediaEntityTag
import io.openbeta.data.testfixtures.remote.mediaFragment
import io.openbeta.data.testfixtures.remote.mediaTagArea
import io.openbeta.data.testfixtures.remote.mediaTagClimb
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

private val ancestors = listOf(
  "usa-id",
  "colorado-id",
  "area",
)

private val areaQuery = AreaQuery(Optional.present("area"))

private val bulkAreaQuery = bulkAreaQuery()

private val areaMediaQuery = areaMediaQuery()

private val updateDescriptionMutation = UpdateAreaDescriptionMutation(
  uuid = "area",
  description = Optional.present("Fun"),
)

private val updateLocationMutation = UpdateAreaLocationMutation(
  uuid = "area",
  areaLocation = Optional.present("Left"),
)

private val updatedDescription = UpdateAreaDescriptionMutation.Data(
  UpdateAreaDescriptionMutation.UpdateArea(
    __typename = "Area",
    uuid = "area",
    content = UpdateAreaDescriptionMutation.Content(
      __typename = "AreaContent",
      description = "Fun",
    ),
    authorMetadata = UpdateAreaDescriptionMutation.AuthorMetadata(
      __typename = "AuthorMetadata",
      updatedAt = 0L,
    ),
  ),
)

private val updatedLocation = UpdateAreaLocationMutation.Data(
  UpdateAreaLocationMutation.UpdateArea(
    __typename = "Area",
    uuid = "area",
    content = UpdateAreaLocationMutation.Content(
      __typename = "AreaContent",
      areaLocation = "Left",
    ),
    authorMetadata = UpdateAreaLocationMutation.AuthorMetadata(
      __typename = "AuthorMetadata",
      updatedAt = 0L,
    ),
  ),
)

private fun bulkAreaQuery(
  ancestorIds: List<String> = ancestors,
  offset: Int = 0,
) = BulkAreaQuery(
  ancestors = ancestorIds,
  limit = DOWNLOAD_PAGE_SIZE,
  offset = offset,
)

private fun areaMediaQuery(offset: Int = 0) = AreaMediaQuery(
  ancestors = ancestors,
  limit = DOWNLOAD_PAGE_SIZE,
  offset = offset,
)

class AreaApolloDataSourceTest {

  private val apolloClient = testApolloClient()
  private val dataSource = AreaApolloDataSource(
    apolloClient = apolloClient,
    apolloStore = apolloClient.apolloStore,
  )

  @Test
  fun getAreaEmitsAreaFromNetwork() = runTest {
    val area = areaQueryArea(areaFragment(uuid = "area"))
    apolloClient.enqueueTestResponse(areaQuery, AreaQuery.Data(area))

    dataSource.getArea("area").test {
      assertEquals(Ok(area), awaitItem())
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun areaIsServedFromCacheOnceFetched() = runTest {
    val area = areaQueryArea(areaFragment(uuid = "area"))
    apolloClient.enqueueTestResponse(areaQuery, AreaQuery.Data(area))
    dataSource.getArea("area").test {
      awaitItem()
      cancelAndIgnoreRemainingEvents()
    }
    apolloClient.enqueueTestNetworkError()

    dataSource.getArea("area").test {
      assertEquals("area", awaitItem().get()?.uuid)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun cachedAreaIsRefreshedFromNetwork() = runTest {
    apolloClient.enqueueTestResponse(
      areaQuery,
      AreaQuery.Data(
        areaQueryArea(
          areaFragment(
            uuid = "area",
            ancestors = emptyList(),
          ),
        ),
      ),
    )
    apolloClient.query(areaQuery).execute()
    apolloClient.enqueueTestResponse(
      areaQuery,
      AreaQuery.Data(areaQueryArea(areaFragment(uuid = "area"))),
    )

    dataSource.getArea("area").test {
      assertEquals(emptyList(), awaitItem().get()?.areaFragment?.ancestors)
      assertEquals(listOf("usa-id", "colorado-id"), awaitItem().get()?.areaFragment?.ancestors)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun areaFollowsDescriptionUpdates() = runTest {
    apolloClient.enqueueTestResponse(
      areaQuery,
      AreaQuery.Data(areaQueryArea(areaFragment(uuid = "area"))),
    )
    apolloClient.enqueueTestResponse(updateDescriptionMutation, updatedDescription)

    dataSource.getArea("area").test {
      assertEquals("Description", awaitItem().get()?.areaFragment?.content?.description)

      dataSource.updateAreaDescription(
        id = "area",
        description = "Fun",
      )
      assertEquals("Fun", awaitItem().get()?.areaFragment?.content?.description)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun missingAreaEmitsNotFoundAndCompletes() = runTest {
    apolloClient.enqueueTestResponse(areaQuery, AreaQuery.Data(area = null))

    dataSource.getArea("area").test {
      assertEquals(Err(Error.HttpError.NotFoundError), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun networkFailureEmitsNetworkErrorAndCompletes() = runTest {
    apolloClient.enqueueTestNetworkError()

    dataSource.getArea("area").test {
      assertEquals(Err(Error.Network), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun downloadReturnsDownloadedAreas() = runTest {
    apolloClient.enqueueTestResponse(
      bulkAreaQuery,
      BulkAreaQuery.Data(listOf(bulkArea())),
    )

    assertEquals(Ok(listOf(bulkArea().bulkAreaFragment)), dataSource.downloadArea(ancestors))
  }

  @Test
  fun downloadWithoutAreasReturnsNotFound() = runTest {
    apolloClient.enqueueTestResponse(bulkAreaQuery, BulkAreaQuery.Data(emptyList()))

    assertEquals(Err(Error.HttpError.NotFoundError), dataSource.downloadArea(ancestors))
  }

  @Test
  fun downloadIsNotServedFromCacheWhenOffline() = runTest {
    cacheDownloads()
    apolloClient.enqueueTestNetworkError()
    apolloClient.enqueueTestNetworkError()

    assertEquals(Err(Error.Network), dataSource.downloadArea(ancestors))
    assertEquals(
      Err(Error.Network),
      dataSource.downloadAreaMediaMetadata(
        ancestors = ancestors,
        areaId = "area",
      ),
    )
  }

  @Test
  fun downloadNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(Err(Error.Network), dataSource.downloadArea(ancestors))
  }

  @Test
  fun mediaMetadataIsCollectedFromEveryArea() = runTest {
    val areaMedia = areaMedium("area-media")
    val subAreaMedia = areaMedium("sub-area-media")
    apolloClient.enqueueTestResponse(
      areaMediaQuery,
      AreaMediaQuery.Data(
        listOf(
          mediaArea(
            uuid = "area",
            media = listOf(areaMedia, null),
          ),
          mediaArea(
            uuid = "sub-area",
            media = listOf(subAreaMedia),
          ),
          mediaArea(
            uuid = "empty-area",
            media = null,
          ),
        ),
      ),
    )

    assertEquals(
      Ok(listOf(areaMedia, subAreaMedia)),
      dataSource.downloadAreaMediaMetadata(
        ancestors = ancestors,
        areaId = "area",
      ),
    )
  }

  @Test
  fun mediaMetadataNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(
      Err(Error.Network),
      dataSource.downloadAreaMediaMetadata(
        ancestors = ancestors,
        areaId = "area",
      ),
    )
  }

  @Test
  fun cachedAreaMediaIncludesMediaOfSubAreasAndClimbs() = runTest {
    cacheDownloads()

    assertEquals(
      setOf(
        CachedMedia(
          id = "area-media",
          mediaUrl = "/area-media.jpg",
          targetIds = setOf("area"),
        ),
        CachedMedia(
          id = "sub-area-media",
          mediaUrl = "/sub-area-media.jpg",
          targetIds = setOf("sub-area"),
        ),
        CachedMedia(
          id = "climb-media",
          mediaUrl = "/climb-media.jpg",
          targetIds = setOf(
            "climb",
            "other",
          ),
        ),
      ),
      dataSource.getCachedAreaMedia("area").toSet(),
    )
  }

  @Test
  fun removingCachedAreaRemovesItsSubAreasClimbsAndGivenMediaOnly() = runTest {
    cacheDownloads()

    dataSource.removeCachedArea(
      id = "area",
      mediaIds = listOf(
        "area-media",
        "sub-area-media",
      ),
    )

    assertEquals(
      setOf(
        "QUERY_ROOT",
        "Organization:org-id",
        "Organization:org-id.content",
        "UserPublicProfile:user-id",
        "MediaWithTags:climb-media",
        "EntityTag:climb-media-climb",
        "EntityTag:climb-media-other",
        "Climb:climb",
        "Area:other",
        "Area:other.aggregate",
        "Area:other.aggregate.byDiscipline",
        "Area:other.authorMetadata",
        "Area:other.content",
        "Area:other.metadata",
      ),
      apolloClient.apolloStore.dump().values.flatMap { records -> records.keys.map { it.key } }.toSet(),
    )
  }

  @Test
  fun removingCachedAreaKeepsTaggedAreaOutsideOfIt() = runTest {
    cacheDownloads()
    cacheMediaTaggedWithOtherArea()

    dataSource.removeCachedArea(
      id = "area",
      mediaIds = listOf("area-media"),
    )

    val otherAreas = apolloClient.query(bulkAreaQuery(listOf("other")))
      .fetchPolicy(CacheOnly)
      .execute()
      .data
      ?.bulkAreas
    assertEquals(listOf("other"), otherAreas?.map { it?.uuid })
  }

  @Test
  fun removingTaggedAreaKeepsPathOfTag() = runTest {
    cacheDownloads()
    cacheMediaTaggedWithOtherArea()

    dataSource.removeCachedArea(
      id = "other",
      mediaIds = emptyList(),
    )

    val media = apolloClient.query(areaMediaQuery)
      .fetchPolicy(CacheOnly)
      .execute()
      .data
      ?.bulkAreas
      ?.single()
      ?.media
      ?.single()
    val tag = assertNotNull(media).mediaFragment.entityTags?.single()
    assertEquals(listOf("USA", "Other"), tag?.area?.pathTokens)
  }

  @Test
  fun updatesSucceedWhenAreaIsReturned() = runTest {
    apolloClient.enqueueTestResponse(updateDescriptionMutation, updatedDescription)
    apolloClient.enqueueTestResponse(updateLocationMutation, updatedLocation)

    assertEquals(
      Ok(Unit),
      dataSource.updateAreaDescription(
        id = "area",
        description = "Fun",
      ),
    )
    assertEquals(
      Ok(Unit),
      dataSource.updateAreaLocation(
        id = "area",
        location = "Left",
      ),
    )
  }

  @Test
  fun updateNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(
      Err(Error.Network),
      dataSource.updateAreaLocation(
        id = "area",
        location = "Left",
      ),
    )
  }

  @Test
  fun updateOfMissingAreaReturnsNotFoundError() = runTest {
    apolloClient.enqueueTestResponse(
      updateDescriptionMutation,
      UpdateAreaDescriptionMutation.Data(updateArea = null),
    )

    assertEquals(
      Err(Error.HttpError.NotFoundError),
      dataSource.updateAreaDescription(
        id = "area",
        description = "Fun",
      ),
    )
  }

  @Test
  fun downloadCollectsAreasFromEveryPage() = runTest {
    val firstPage = List(DOWNLOAD_PAGE_SIZE) { index -> bulkArea("area-$index") }
    val lastPage = listOf(bulkArea("last-area"))
    apolloClient.enqueueTestResponse(bulkAreaQuery, BulkAreaQuery.Data(firstPage))
    apolloClient.enqueueTestResponse(
      bulkAreaQuery(offset = DOWNLOAD_PAGE_SIZE),
      BulkAreaQuery.Data(lastPage),
    )

    assertEquals(
      Ok((firstPage + lastPage).map { area -> area.bulkAreaFragment }),
      dataSource.downloadArea(ancestors),
    )
  }

  @Test
  fun downloadEndsWithEmptyPageWhenLastPageIsFull() = runTest {
    val fullPage = List(DOWNLOAD_PAGE_SIZE) { index -> bulkArea("area-$index") }
    apolloClient.enqueueTestResponse(bulkAreaQuery, BulkAreaQuery.Data(fullPage))
    apolloClient.enqueueTestResponse(
      bulkAreaQuery(offset = DOWNLOAD_PAGE_SIZE),
      BulkAreaQuery.Data(emptyList()),
    )

    assertEquals(
      Ok(fullPage.map { area -> area.bulkAreaFragment }),
      dataSource.downloadArea(ancestors),
    )
  }

  @Test
  fun downloadFailsWhenLaterPageFails() = runTest {
    val firstPage = List(DOWNLOAD_PAGE_SIZE) { index -> bulkArea("area-$index") }
    apolloClient.enqueueTestResponse(bulkAreaQuery, BulkAreaQuery.Data(firstPage))
    apolloClient.enqueueTestNetworkError()

    assertEquals(Err(Error.Network), dataSource.downloadArea(ancestors))
  }

  @Test
  fun mediaMetadataIsCollectedAndCachedFromEveryPage() = runTest {
    val firstMedia = taggedAreaMedium("first-media", "area")
    val lastMedia = taggedAreaMedium("last-media", "area")
    val firstPage = List(DOWNLOAD_PAGE_SIZE) { index ->
      mediaArea(
        uuid = "area-$index",
        media = if (index == 0) listOf(firstMedia) else null,
      )
    }
    val lastPage = listOf(
      mediaArea(
        uuid = "last-area",
        media = listOf(lastMedia),
      ),
    )
    apolloClient.enqueueTestResponse(areaMediaQuery, AreaMediaQuery.Data(firstPage))
    apolloClient.enqueueTestResponse(
      areaMediaQuery(offset = DOWNLOAD_PAGE_SIZE),
      AreaMediaQuery.Data(lastPage),
    )

    assertEquals(
      Ok(listOf(firstMedia, lastMedia)),
      dataSource.downloadAreaMediaMetadata(
        ancestors = ancestors,
        areaId = "area",
      ),
    )
    assertEquals(listOf("first-media"), dataSource.getCachedAreaMedia("area-0").map { it.id })
    assertEquals(listOf("last-media"), dataSource.getCachedAreaMedia("last-area").map { it.id })
  }

  private fun bulkArea(uuid: String = "area") = BulkAreaQuery.BulkArea(
    __typename = "Area",
    uuid = uuid,
    bulkAreaFragment = BulkAreaFragment(
      __typename = "Area",
      children = null,
      climbs = null,
      uuid = uuid,
      areaFragment = areaFragment(uuid = uuid),
    ),
  )

  private suspend fun cacheDownloads() {
    apolloClient.enqueueTestResponse(
      bulkAreaQuery(listOf("other")),
      BulkAreaQuery.Data(listOf(cachedBulkArea(bulkAreaFragment(subtreeAreaFragment(uuid = "other"))))),
    )
    apolloClient.query(bulkAreaQuery(listOf("other"))).execute()
    apolloClient.enqueueTestResponse(
      bulkAreaQuery,
      BulkAreaQuery.Data(
        listOf(
          cachedBulkArea(
            bulkAreaFragment(
              areaFragment = subtreeAreaFragment(
                uuid = "area",
                climbIds = listOf("climb"),
              ),
              climbs = listOf(climbFragment(uuid = "climb")),
            ).copy(
              children = listOf(
                BulkAreaFragment.Child(
                  __typename = "Area",
                  uuid = "sub-area",
                  areaName = "Sub-area",
                  totalClimbs = 0,
                  children = null,
                  metadata = BulkAreaFragment.Metadata(
                    __typename = "AreaMetadata",
                    leftRightIndex = null,
                  ),
                ),
              ),
            ),
          ),
          cachedBulkArea(bulkAreaFragment(subtreeAreaFragment(uuid = "sub-area"))),
        ),
      ),
    )
    dataSource.downloadArea(ancestors)
    apolloClient.enqueueTestResponse(
      areaMediaQuery,
      AreaMediaQuery.Data(
        listOf(
          mediaArea(
            uuid = "area",
            media = listOf(taggedAreaMedium("area-media", "area")),
            climbs = listOf(
              AreaMediaQuery.Climb(
                __typename = "Climb",
                media = listOf(
                  taggedClimbMedium(
                    "climb-media",
                    "climb",
                    "other",
                  ),
                ),
                uuid = "climb",
              ),
            ),
          ),
          mediaArea(
            uuid = "sub-area",
            media = listOf(taggedAreaMedium("sub-area-media", "sub-area")),
          ),
        ),
      ),
    )
    dataSource.downloadAreaMediaMetadata(
      ancestors = ancestors,
      areaId = "area",
    )
  }

  private suspend fun cacheMediaTaggedWithOtherArea() {
    val media = AreaMediaQuery.Medium(
      __typename = "MediaWithTags",
      id = "area-media",
      mediaFragment = mediaFragment(
        id = "area-media",
        entityTags = listOf(
          mediaEntityTag(
            area = mediaTagArea(
              uuid = "other",
              pathTokens = listOf("USA", "Other"),
            ),
          ),
        ),
      ),
    )
    apolloClient.enqueueTestResponse(
      areaMediaQuery,
      AreaMediaQuery.Data(
        listOf(
          mediaArea(
            uuid = "area",
            media = listOf(media),
          ),
        ),
      ),
    )
    dataSource.downloadAreaMediaMetadata(
      ancestors = ancestors,
      areaId = "area",
    )
  }

  private fun taggedAreaMedium(
    id: String,
    targetId: String,
  ) = AreaMediaQuery.Medium(
    __typename = "MediaWithTags",
    id = id,
    mediaFragment = taggedMediaFragment(
      id = id,
      targetIds = listOf(targetId),
    ),
  )

  private fun taggedClimbMedium(
    id: String,
    vararg targetIds: String,
  ) = AreaMediaQuery.Medium1(
    __typename = "MediaWithTags",
    id = id,
    mediaFragment = taggedMediaFragment(
      id = id,
      targetIds = targetIds.toList(),
    ),
  )

  private fun taggedMediaFragment(
    id: String,
    targetIds: List<String>,
  ) = mediaFragment(
    id = id,
    mediaUrl = "/$id.jpg",
    entityTags = targetIds.map { targetId ->
      mediaEntityTag(
        id = "$id-$targetId",
        area = if (targetId == "climb") null else mediaTagArea(uuid = targetId),
        climb = if (targetId == "climb") mediaTagClimb(uuid = targetId) else null,
      )
    },
  )

  private fun subtreeAreaFragment(
    uuid: String,
    climbIds: List<String> = emptyList(),
  ) = areaFragment(
    uuid = uuid,
    aggregate = areaFragmentAggregate(),
    climbs = climbIds.map { climbId ->
      areaFragmentClimb(
        uuid = climbId,
        numberOfPitches = 2,
      )
    },
    organizations = listOf(areaFragmentOrganization()),
  )

  private fun cachedBulkArea(bulkAreaFragment: BulkAreaFragment) = BulkAreaQuery.BulkArea(
    __typename = "Area",
    uuid = bulkAreaFragment.uuid,
    bulkAreaFragment = bulkAreaFragment,
  )

  private fun areaMedium(id: String) = AreaMediaQuery.Medium(
    __typename = "MediaWithTags",
    id = id,
    mediaFragment = mediaFragment(
      id = id,
      mediaUrl = "/$id.jpg",
    ),
  )

  private fun mediaArea(
    uuid: String,
    media: List<AreaMediaQuery.Medium?>?,
    climbs: List<AreaMediaQuery.Climb?>? = null,
  ) = AreaMediaQuery.BulkArea(
    __typename = "Area",
    uuid = uuid,
    media = media,
    climbs = climbs,
  )
}
