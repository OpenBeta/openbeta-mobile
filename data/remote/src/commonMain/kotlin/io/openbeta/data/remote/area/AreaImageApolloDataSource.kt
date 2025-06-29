package io.openbeta.data.remote.area

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.memoryCacheOnly
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

class AreaImageApolloDataSource(
  private val apolloClient: ApolloClient,
) : AreaImageRemoteDataSource {

  override suspend fun getImages(
    areaId: String,
    after: String?,
    numberPerPage: Int,
  ) = try {
    log.i {
      val afterText = after?.let { "after $it " } ?: ""
      "Fetching images ${afterText}for area with id: $areaId"
    }

    val query = AreaImagesQuery(
      uuid = Optional.present(areaId),
      after = Optional.presentIfNotNull(after),
      numberPerPage = Optional.present(numberPerPage),
    )
    val response = apolloClient.query(query)
      .memoryCacheOnly(true)
      .execute()
      .dataAssertNoErrors

    requireNotNull(response.area?.mediaPagination) {
      "No images found for area with id $areaId"
    }.let { Result.success(it) }
  } catch (e: ApolloNetworkException) {
    log.e(e) {
      val afterText = after?.let { "after $it " } ?: ""
      "Error fetching images ${afterText}for area with id $areaId"
    }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) {
      val afterText = after?.let { "after $it " } ?: ""
      "Error fetching images ${afterText}for area with id $areaId"
    }
    Result.failure(Error.HttpError.UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) {
      val afterText = after?.let { "after $it " } ?: ""
      "Error fetching images ${afterText}for area with id $areaId"
    }
    Result.failure(Error.HttpError.NotFoundError)
  }
}
