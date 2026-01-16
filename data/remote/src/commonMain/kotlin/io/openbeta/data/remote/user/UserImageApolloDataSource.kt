package io.openbeta.data.remote.user

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.memoryCacheOnly
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import io.openbeta.data.remote.UserMediaQuery
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class UserImageApolloDataSource(
  private val apolloClient: ApolloClient,
) : UserImageRemoteDataSource {

  override suspend fun getImages(
    userId: String,
    after: String?,
    numberPerPage: Int,
  ) = try {
    log.i {
      val afterText = after?.let { "after $it " } ?: ""
      "Fetching images ${afterText}for user with id: $userId"
    }

    val query = UserMediaQuery(
      userId = userId,
      after = Optional.presentIfNotNull(after),
      first = numberPerPage,
    )
    val response = apolloClient.query(query)
      .memoryCacheOnly(true)
      .execute()
      .dataAssertNoErrors

    requireNotNull(response.getUserMediaPagination) {
      "No images found for user with id $userId"
    }.let { Result.success(it) }
  } catch (e: ApolloNetworkException) {
    log.e(e) {
      val afterText = after?.let { "after $it " } ?: ""
      "Error fetching images ${afterText}for user with id $userId"
    }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) {
      val afterText = after?.let { "after $it " } ?: ""
      "Error fetching images ${afterText}for user with id $userId"
    }
    Result.failure(Error.HttpError.UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) {
      val afterText = after?.let { "after $it " } ?: ""
      "Error fetching images ${afterText}for user with id $userId"
    }
    Result.failure(Error.HttpError.NotFoundError)
  }
}
