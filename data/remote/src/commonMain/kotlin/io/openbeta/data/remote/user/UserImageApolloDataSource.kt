package io.openbeta.data.remote.user

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.memoryCacheOnly
import io.openbeta.data.remote.UserMediaQuery
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.toApiError

internal class UserImageApolloDataSource(
  private val apolloClient: ApolloClient,
) : UserImageRemoteDataSource {

  override suspend fun getImages(
    userId: String,
    after: String?,
    numberPerPage: Int,
  ): Result<UserMediaQuery.GetUserMediaPagination> {
    log.i {
      val afterText = after?.let { "after $it" } ?: ""
      "Fetching images $afterText for user with id: $userId"
    }

    val query = UserMediaQuery(
      userId = userId,
      after = Optional.presentIfNotNull(after),
      first = numberPerPage,
    )
    val response = apolloClient.query(query)
      .memoryCacheOnly(true)
      .execute()

    response.exception?.let {
      log.e(it) {
        val afterText = after?.let { "after $it" } ?: ""
        "Error fetching images $afterText for user with id: $userId"
      }
      return Result.failure(it.toApiError())
    }

    val data = response.dataAssertNoErrors
    val pagination = requireNotNull(data.getUserMediaPagination) {
      "No images found for user with id $userId"
    }

    return Result.success(pagination)
  }
}
