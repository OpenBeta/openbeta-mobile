package io.openbeta.data.remote.media

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.AddMediaMutation
import io.openbeta.data.remote.fragment.MediaFragment
import io.openbeta.data.remote.type.EmbeddedEntityInput
import io.openbeta.data.remote.type.NewMediaObjectInput
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError

/**
 * Implementation of [MediaRemoteDataSource] backed by Apollo.
 */
class MediaApolloDataSource(
  private val apolloClient: ApolloClient,
) : MediaRemoteDataSource {

  override suspend fun addImage(
    userId: String,
    url: String,
    entityId: String,
    entityType: Int,
  ): ErrorOr<MediaFragment> {
    log.i { "Adding image to entity $entityId with type $entityType" }

    val input = NewMediaObjectInput(
      userUuid = userId,
      width = 0, // not needed by the server
      height = 0, // not needed by the server
      format = "jpeg",
      size = 0, // not needed by the server
      mediaUrl = url,
      entityTag = Optional.present(
        EmbeddedEntityInput(
          entityId = entityId,
          entityType = entityType,
        ),
      ),
    )

    val mutation = AddMediaMutation(Optional.present(listOf(input)))

    val response = apolloClient.mutation(mutation).execute()

    response.exception?.let { e ->
      log.e(e) { "Error adding image to entity $entityId with type $entityType" }
      return Err(e.toApiError())
    }

    val image = requireNotNull(response.dataAssertNoErrors.addMediaObjects?.firstOrNull()) {
      "No image returned after adding image to entity $entityId"
    }

    log.i { "Added image to entity $entityId with type $entityType" }

    return Ok(image.mediaFragment)
  }
}
