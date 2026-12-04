package io.openbeta.data.remote.user

import com.apollographql.apollo.ApolloClient
import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.toApiError

internal class UserApolloDataSource(
  private val apolloClient: ApolloClient,
) : UserRemoteDataSource {

  override suspend fun getUserById(id: String): Result<UserQuery.GetUserPublicProfileByUuid> {
    log.i { "Fetching user with id: $id" }

    val query = UserQuery(id)
    val response = apolloClient.query(query).execute()

    response.exception?.let {
      log.e(it) { "Error fetching user with id: $id" }
      return Result.failure(it.toApiError())
    }

    val user = requireNotNull(response.dataAssertNoErrors.getUserPublicProfileByUuid) {
      "No user found with id $id"
    }

    return Result.success(user)
  }

  override suspend fun getUserByUsername(username: String): Result<UserByUsernameQuery.Profile> {
    log.i { "Fetching user with username: $username" }

    val query = UserByUsernameQuery(username)
    val response = apolloClient.query(query).execute()

    response.exception?.let {
      log.e(it) { "Error fetching user with username: $username" }
      return Result.failure(it.toApiError())
    }

    val userPage = requireNotNull(response.dataAssertNoErrors.getUserPublicPage?.profile) {
      "No user found with username $username"
    }

    return Result.success(userPage)
  }
}
