package io.openbeta.data.remote.media

import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.testing.MapTestNetworkTransport
import com.apollographql.apollo.testing.registerTestNetworkError
import com.apollographql.apollo.testing.registerTestResponse
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.AddMediaMutation
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.remote.type.EmbeddedEntityInput
import io.openbeta.data.remote.type.NewMediaObjectInput
import io.openbeta.data.testfixtures.remote.mediaFragment
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private val addMediaMutation = AddMediaMutation(
  Optional.present(
    listOf(
      NewMediaObjectInput(
        userUuid = "user",
        width = 0,
        height = 0,
        format = "jpeg",
        size = 0,
        mediaUrl = "/image.jpg",
        entityTag = Optional.present(
          EmbeddedEntityInput(
            entityId = "climb",
            entityType = 0,
          ),
        ),
      ),
    ),
  ),
)

class MediaApolloDataSourceTest {

  private val apolloClient = testApolloClient(MapTestNetworkTransport())
  private val dataSource = MediaApolloDataSource(apolloClient)

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun addedImageIsReturned() = runTest {
    apolloClient.registerTestResponse(
      addMediaMutation,
      AddMediaMutation.Data(
        listOf(
          AddMediaMutation.AddMediaObject(
            __typename = "MediaWithTags",
            id = "media-id",
            mediaFragment = mediaFragment(),
          ),
        ),
      ),
    )

    assertEquals(
      Ok(mediaFragment()),
      dataSource.addImage(
        userId = "user",
        url = "/image.jpg",
        entityId = "climb",
        entityType = 0,
      ),
    )
  }

  @Test
  fun networkFailureReturnsNetworkError() = runTest {
    apolloClient.registerTestNetworkError(addMediaMutation)

    assertEquals(
      Err(Error.Network),
      dataSource.addImage(
        userId = "user",
        url = "/image.jpg",
        entityId = "climb",
        entityType = 0,
      ),
    )
  }
}
