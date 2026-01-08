package io.openbeta.data.remote.media

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import io.openbeta.data.remote.AddMediaMutation
import io.openbeta.data.remote.type.EmbeddedEntityInput
import io.openbeta.data.remote.type.NewMediaObjectInput
import io.openbeta.util.common.error.Error.HttpError.UnknownError
import io.openbeta.util.common.error.Error.Network
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class MediaApolloDataSource(
  private val apolloClient: ApolloClient,
) : MediaRemoteDataSource {

  override suspend fun addImage(
    userId: String,
    url: String,
    entityId: String,
    entityType: Int,
  ) = try {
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

    apolloClient.mutation(mutation)
      .execute()
      .dataAssertNoErrors

    log.i { "Adding image to entity $entityId with type $entityType" }

    Result.success(Unit)
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error adding image to entity $entityId with type $entityType" }

    Result.failure(Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error adding image to entity $entityId with type $entityType" }

    Result.failure(UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) { "Error adding image to entity $entityId with type $entityType" }

    Result.failure(UnknownError)
  }
}
