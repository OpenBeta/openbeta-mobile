package io.openbeta.data.remote.climb

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.ClimbImagesQuery
import io.openbeta.data.remote.cache.cacheAndNetwork
import io.openbeta.data.remote.cache.doNotWriteToDisk
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Implementation of [ClimbImageRemoteDataSource] backed by Apollo.
 */
@Suppress("detekt:StringLiteralDuplication")
class ClimbImageApolloDataSource(
  private val apolloClient: ApolloClient,
) : ClimbImageRemoteDataSource {

  override fun getImages(
    climbId: String,
    after: String?,
    numberPerPage: Int,
  ): Flow<ErrorOr<ClimbImagesQuery.MediaPagination>> {
    val afterText = after?.let { "after $it" }.orEmpty()
    log.i {
      "Fetching images $afterText for climb with id: $climbId"
    }

    val query = ClimbImagesQuery(
      uuid = Optional.present(climbId),
      after = Optional.presentIfNotNull(after),
      numberPerPage = Optional.present(numberPerPage),
    )
    return apolloClient.query(query)
      .doNotWriteToDisk()
      .cacheAndNetwork()
      .map { response ->
        response.exception?.let { throw it }

        val pagination = requireNotNull(response.data?.climb?.mediaPagination) {
          "No images found for climb with id $climbId"
        }
        Ok(pagination) as ErrorOr<ClimbImagesQuery.MediaPagination>
      }
      .catch { e ->
        log.e(e) { "Error fetching images $afterText for climb with id: $climbId" }
        emit(Err(e.toApiError()))
      }
  }
}
