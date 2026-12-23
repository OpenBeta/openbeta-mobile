package io.openbeta.data.remote.area

import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.get
import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.testfixtures.remote.mediaFragment
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private const val PAGE_SIZE = 2

class AreaImageApolloDataSourceTest {

  private val apolloClient = testApolloClient()
  private val dataSource = AreaImageApolloDataSource(apolloClient)

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun previouslyLoadedImagesAreEmittedBeforeNewImages() = runTest {
    enqueueImages("1")
    assertEquals(listOf(listOf("1")), loadImageIds())

    enqueueImages("2", "1")
    assertEquals(listOf(listOf("1"), listOf("2", "1")), loadImageIds())
  }

  @Test
  fun networkErrorIsOnlyEmittedWithoutPreviouslyLoadedImages() = runTest {
    apolloClient.enqueueTestNetworkError()
    assertEquals(
      listOf(Err(Error.Network)),
      dataSource.getImages(
        areaId = "area",
        numberPerPage = PAGE_SIZE,
      ).toList(),
    )

    enqueueImages("1")
    loadImageIds()
    apolloClient.enqueueTestNetworkError()
    assertEquals(listOf(listOf("1")), loadImageIds())
  }

  @Test
  fun pageAfterCacheCursorIsNotRequestedFromNetwork() = runTest {
    assertEquals(
      listOf(Err(Error.HttpError.UnknownError)),
      dataSource.getImages(
        areaId = "area",
        after = "MediaWithTags:missing",
        numberPerPage = PAGE_SIZE,
      ).toList(),
    )
  }

  private suspend fun loadImageIds() = dataSource.getImages(
    areaId = "area",
    numberPerPage = PAGE_SIZE,
  ).toList().map { result -> result.get()?.mediaConnection?.edges?.map { edge -> edge.node?.id } }

  private fun enqueueImages(vararg ids: String) = apolloClient.enqueueTestResponse(
    AreaImagesQuery(
      uuid = Optional.present("area"),
      after = Optional.absent(),
      numberPerPage = Optional.present(PAGE_SIZE),
    ),
    AreaImagesQuery.Data(
      AreaImagesQuery.Area(
        __typename = "Area",
        uuid = "area",
        mediaPagination = AreaImagesQuery.MediaPagination(
          __typename = "AreaMedia",
          areaUuid = "area",
          mediaConnection = AreaImagesQuery.MediaConnection(
            __typename = "MediaConnection",
            edges = ids.map { id ->
              AreaImagesQuery.Edge(
                __typename = "MediaEdge",
                cursor = "1700000000000_$id",
                node = AreaImagesQuery.Node(
                  __typename = "MediaWithTags",
                  id = id,
                  mediaFragment = mediaFragment(id = id),
                ),
              )
            },
            pageInfo = AreaImagesQuery.PageInfo(
              __typename = "PageInfo",
              totalItems = ids.size,
              hasNextPage = false,
            ),
          ),
        ),
      ),
    ),
  )
}
