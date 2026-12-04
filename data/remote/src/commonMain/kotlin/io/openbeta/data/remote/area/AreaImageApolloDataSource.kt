package io.openbeta.data.remote.area

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.data.remote.cache.doNotWriteToDisk
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.toApiError

class AreaImageApolloDataSource(
  private val apolloClient: ApolloClient,
) : AreaImageRemoteDataSource {

  override suspend fun getImages(
    areaId: String,
    after: String?,
    numberPerPage: Int,
  ): Result<AreaImagesQuery.MediaPagination> {
    log.i {
      val afterText = after?.let { "after $it " }.orEmpty()
      "Fetching images ${afterText}for area with id: $areaId"
    }

    val query = AreaImagesQuery(
      uuid = Optional.present(areaId),
      after = Optional.presentIfNotNull(after),
      numberPerPage = Optional.present(numberPerPage),
    )
    val response = apolloClient.query(query)
      .doNotWriteToDisk()
      .execute()

    response.exception?.let { e ->
      log.e(e) { "Error fetching images for area with id: $areaId" }
      return Result.failure(e.toApiError())
    }

    val data = response.dataAssertNoErrors
    val area = data.area
    val pagination = requireNotNull(area?.mediaPagination) {
      "No images found for area with id $areaId"
    }

    return Result.success(pagination)
  }
}
