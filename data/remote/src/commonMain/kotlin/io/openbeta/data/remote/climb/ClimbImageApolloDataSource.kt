package io.openbeta.data.remote.climb

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.ClimbImagesQuery
import io.openbeta.data.remote.cache.doNotWriteToDisk
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError

/**
 * Implementation of [ClimbImageRemoteDataSource] backed by Apollo.
 */
@Suppress("detekt:StringLiteralDuplication")
class ClimbImageApolloDataSource(
  private val apolloClient: ApolloClient,
) : ClimbImageRemoteDataSource {

  override suspend fun getImages(
    climbId: String,
    after: String?,
    numberPerPage: Int,
  ): ErrorOr<ClimbImagesQuery.MediaPagination> {
    val afterText = after?.let { "after $it" }.orEmpty()
    log.i {
      "Fetching images $afterText for climb with id: $climbId"
    }

    val query = ClimbImagesQuery(
      uuid = Optional.present(climbId),
      after = Optional.presentIfNotNull(after),
      numberPerPage = Optional.present(numberPerPage),
    )
    val response = apolloClient.query(query)
      .doNotWriteToDisk()
      .execute()

    response.exception?.let { e ->
      log.e(e) {
        "Error fetching images $afterText for climb with id: $climbId"
      }
      return Err(e.toApiError())
    }

    val pagination = requireNotNull(response.dataAssertNoErrors.climb?.mediaPagination) {
      "No images found for climb with id $climbId"
    }

    return Ok(pagination)
  }
}
