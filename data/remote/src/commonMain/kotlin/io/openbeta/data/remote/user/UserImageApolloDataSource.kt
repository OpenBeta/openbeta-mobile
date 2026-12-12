package io.openbeta.data.remote.user

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.cache.normalized.memoryCacheOnly
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.UserMediaQuery
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError

internal class UserImageApolloDataSource(
  private val apolloClient: ApolloClient,
) : UserImageRemoteDataSource {

  override suspend fun getImages(
    userId: String,
    after: String?,
    numberPerPage: Int,
  ): ErrorOr<UserMediaQuery.GetUserMediaPagination> {
    val afterText = if (after != null) "after $after" else ""
    log.i { "Fetching images $afterText for user with id: $userId" }

    val query = UserMediaQuery(
      userId = userId,
      after = Optional.presentIfNotNull(after),
      first = numberPerPage,
    )
    val response = apolloClient.query(query)
      .memoryCacheOnly(true)
      .execute()

    response.exception?.let { e ->
      log.e(e) { "Error fetching images $afterText for user with id: $userId" }
      return Err(e.toApiError())
    }

    val data = response.dataAssertNoErrors
    val pagination = requireNotNull(data.getUserMediaPagination) {
      "No images found for user with id $userId"
    }

    return Ok(pagination)
  }
}
