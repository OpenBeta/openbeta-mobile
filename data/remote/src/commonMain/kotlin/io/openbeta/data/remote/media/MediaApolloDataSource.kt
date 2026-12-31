package io.openbeta.data.remote.media

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.map
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.remote.AddMediaMutation
import io.openbeta.data.remote.toResult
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
    description: String?,
  ): ErrorOr<Unit> {
    log.i { "Adding image to entity $entityId with type $entityType" }

    val input = NewMediaObjectInput(
      userUuid = userId,
      width = 0, // not needed by the server
      height = 0, // not needed by the server
      format = "jpeg",
      size = 0, // not needed by the server
      mediaUrl = url,
      description = Optional.presentIfNotNull(description),
      entityTag = Optional.present(
        EmbeddedEntityInput(
          entityId = entityId,
          entityType = entityType,
        ),
      ),
    )

    val mutation = AddMediaMutation(Optional.present(listOf(input)))

    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error adding image to entity $entityId with type $entityType" } }
      .mapError { it.toApiError() }
      .onOk { log.i { "Successfully added image to entity $entityId with type $entityType" } }
      .map { }
  }
}
