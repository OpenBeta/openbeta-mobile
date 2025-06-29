package io.openbeta.data.remote.climb

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.memoryCacheOnly
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import io.openbeta.data.remote.ClimbImagesQuery
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

class ClimbImageApolloDataSource(
  private val apolloClient: ApolloClient,
) : ClimbImageRemoteDataSource {

  override suspend fun getImages(
    climbId: String,
    after: String?,
    numberPerPage: Int,
  ) = try {
    log.i {
      val afterText = after?.let { "after $it " } ?: ""
      "Fetching images ${afterText}for climb with id: $climbId"
    }

    val query = ClimbImagesQuery(
      uuid = Optional.present(climbId),
      after = Optional.presentIfNotNull(after),
      numberPerPage = Optional.present(numberPerPage),
    )
    val response = apolloClient.query(query)
      .memoryCacheOnly(true)
      .execute()
      .dataAssertNoErrors

    requireNotNull(response.climb?.mediaPagination) {
      "No images found for climb with id $climbId"
    }.let { Result.success(it) }
  } catch (e: ApolloNetworkException) {
    log.e(e) {
      val afterText = after?.let { "after $it " } ?: ""
      "Error fetching images ${afterText}for climb with id $climbId"
    }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) {
      val afterText = after?.let { "after $it " } ?: ""
      "Error fetching images ${afterText}for climb with id $climbId"
    }
    Result.failure(Error.HttpError.UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) {
      val afterText = after?.let { "after $it " } ?: ""
      "Error fetching images ${afterText}for climb with id $climbId"
    }
    Result.failure(Error.HttpError.NotFoundError)
  }
}
