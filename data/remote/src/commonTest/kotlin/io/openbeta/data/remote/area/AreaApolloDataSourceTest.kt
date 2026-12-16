package io.openbeta.data.remote.area

import app.cash.turbine.test
import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.get
import com.github.michaelbull.result.map
import io.openbeta.data.remote.AreaMediaQuery
import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.BulkAreaQuery
import io.openbeta.data.remote.UpdateAreaDescriptionMutation
import io.openbeta.data.remote.UpdateAreaLocationMutation
import io.openbeta.data.remote.fragment.BulkAreaFragment
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.testfixtures.remote.areaFragment
import io.openbeta.data.testfixtures.remote.areaQueryArea
import io.openbeta.data.testfixtures.remote.mediaFragment
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private val ancestors = listOf(
  "usa-id",
  "colorado-id",
  "area",
)

private val areaQuery = AreaQuery(Optional.present("area"))

private val bulkAreaQuery = BulkAreaQuery(ancestors)

private val areaMediaQuery = AreaMediaQuery(ancestors)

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

class AreaApolloDataSourceTest {

  private val apolloClient = testApolloClient()
  private val dataSource = AreaApolloDataSource(apolloClient)

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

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

    dataSource.getArea("area").test {
      assertEquals("area", awaitItem().get()?.uuid)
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
  fun downloadSucceedsWhenAreasAreReturned() = runTest {
    apolloClient.enqueueTestResponse(
      bulkAreaQuery,
      BulkAreaQuery.Data(listOf(bulkArea())),
    )

    assertEquals(Ok(Unit), dataSource.downloadArea(ancestors))
  }

  @Test
  fun downloadWithoutAreasThrows() = runTest {
    apolloClient.enqueueTestResponse(bulkAreaQuery, BulkAreaQuery.Data(emptyList()))

    assertFailsWith<IllegalArgumentException> {
      dataSource.downloadArea(ancestors)
    }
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
      Ok(listOf(areaMedia.mediaFragment, subAreaMedia.mediaFragment)),
      dataSource.downloadAreaMediaMetadata(
        ancestors = ancestors,
        areaId = "area",
      ),
    )
  }

  @Test
  fun mediaMetadataIncludesClimbMediaOnce() = runTest {
    val sharedMedia = areaMedium("shared-media")
    apolloClient.enqueueTestResponse(
      areaMediaQuery,
      AreaMediaQuery.Data(
        listOf(
          mediaArea(
            uuid = "area",
            media = listOf(sharedMedia),
            climbs = listOf(
              AreaMediaQuery.Climb(
                __typename = "Climb",
                uuid = "climb",
                media = listOf(
                  climbMedium("climb-media"),
                  climbMedium("shared-media"),
                ),
              ),
            ),
          ),
        ),
      ),
    )

    assertEquals(
      Ok(listOf("shared-media", "climb-media")),
      dataSource.downloadAreaMediaMetadata(
        ancestors = ancestors,
        areaId = "area",
      ).map { media -> media.map { it.id } },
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
  fun updateOfMissingAreaThrows() = runTest {
    apolloClient.enqueueTestResponse(
      updateDescriptionMutation,
      UpdateAreaDescriptionMutation.Data(updateArea = null),
    )

    assertFailsWith<IllegalArgumentException> {
      dataSource.updateAreaDescription(
        id = "area",
        description = "Fun",
      )
    }
  }

  private fun bulkArea() = BulkAreaQuery.BulkArea(
    __typename = "Area",
    uuid = "area",
    bulkAreaFragment = BulkAreaFragment(
      __typename = "Area",
      children = null,
      climbs = null,
      uuid = "area",
      areaFragment = areaFragment(uuid = "area"),
    ),
  )

  private fun areaMedium(id: String) = AreaMediaQuery.Medium(
    __typename = "MediaWithTags",
    id = id,
    mediaFragment = mediaFragment(
      id = id,
      mediaUrl = "/$id.jpg",
    ),
  )

  private fun climbMedium(id: String) = AreaMediaQuery.Medium1(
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
