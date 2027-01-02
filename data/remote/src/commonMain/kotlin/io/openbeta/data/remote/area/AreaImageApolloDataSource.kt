package io.openbeta.data.remote.area

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.cache.normalized.FetchPolicy.NetworkOnly
import com.apollographql.cache.normalized.fetchPolicy
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.onErr
import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.data.remote.cache.doNotWriteToDisk
import io.openbeta.data.remote.cache.mediaPage
import io.openbeta.data.remote.media.IMAGE_PAGE_SIZE
import io.openbeta.data.remote.toResult
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Implementation of [AreaImageRemoteDataSource] backed by Apollo.
 */
internal class AreaImageApolloDataSource(
  private val apolloClient: ApolloClient,
  private val areaImageCache: AreaImageCache,
) : AreaImageRemoteDataSource {

  override fun watchCachedImages(areaId: String) = areaImageCache.watchImages(areaId)

  override suspend fun loadImages(
    areaId: String,
    after: String?,
  ): ErrorOr<AreaImagesQuery.MediaPagination> {
    log.i {
      val afterText = after?.let { "after $it " }.orEmpty()
      "Loading images ${afterText}for area with id: $areaId"
    }

    val query = AreaImagesQuery(
      uuid = Optional.present(areaId),
      after = Optional.presentIfNotNull(after),
      numberPerPage = Optional.present(IMAGE_PAGE_SIZE),
    )
    return apolloClient.query(query)
      .fetchPolicy(NetworkOnly)
      .doNotWriteToDisk()
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error loading images for area with id: $areaId" } }
      .mapError { it.toApiError() }
      .andThen { page ->
        val images = areaImageCache.addPage(
          areaId = areaId,
          after = after,
          page = page,
        )
        if (images != null) Ok(images) else Err(Error.HttpError.NotFoundError)
      }
  }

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
      .mediaPage(after)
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
