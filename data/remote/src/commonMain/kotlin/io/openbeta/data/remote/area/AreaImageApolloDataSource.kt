package io.openbeta.data.remote.area

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.data.remote.cache.cacheAndNetwork
import io.openbeta.data.remote.cache.doNotWriteToDisk
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Implementation of [AreaImageRemoteDataSource] backed by Apollo.
 */
class AreaImageApolloDataSource(
  private val apolloClient: ApolloClient,
) : AreaImageRemoteDataSource {

  override fun getImages(
    areaId: String,
    after: String?,
    numberPerPage: Int,
  ): Flow<ErrorOr<AreaImagesQuery.MediaPagination>> {
    log.i {
      val afterText = after?.let { "after $it " }.orEmpty()
      "Fetching images ${afterText}for area with id: $areaId"
    }

    val query = AreaImagesQuery(
      uuid = Optional.present(areaId),
      after = Optional.presentIfNotNull(after),
      numberPerPage = Optional.present(numberPerPage),
    )
    return apolloClient.query(query)
      .doNotWriteToDisk()
      .cacheAndNetwork()
      .map { response ->
        response.exception?.let { throw it }

        val pagination = requireNotNull(response.data?.area?.mediaPagination) {
          "No images found for area with id $areaId"
        }
        Ok(pagination) as ErrorOr<AreaImagesQuery.MediaPagination>
      }
      .catch { e ->
        log.e(e) { "Error fetching images for area with id: $areaId" }
        emit(Err(e.toApiError()))
      }
  }
}
