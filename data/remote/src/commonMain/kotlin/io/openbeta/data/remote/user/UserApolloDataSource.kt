package io.openbeta.data.remote.user

import com.apollographql.apollo.ApolloClient
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError

internal class UserApolloDataSource(
  private val apolloClient: ApolloClient,
) : UserRemoteDataSource {

  override suspend fun getUserById(id: String): ErrorOr<UserQuery.GetUserPublicProfileByUuid> {
    log.i { "Fetching user with id: $id" }

    val query = UserQuery(id)
    val response = apolloClient.query(query).execute()

    response.exception?.let { e ->
      log.e(e) { "Error fetching user with id: $id" }
      return Err(e.toApiError())
    }

    val user = requireNotNull(response.dataAssertNoErrors.getUserPublicProfileByUuid) {
      "No user found with id $id"
    }

    return Ok(user)
  }

  override suspend fun getUserByUsername(username: String): ErrorOr<UserByUsernameQuery.Profile> {
    log.i { "Fetching user with username: $username" }

    val query = UserByUsernameQuery(username)
    val response = apolloClient.query(query).execute()

    response.exception?.let { e ->
      log.e(e) { "Error fetching user with username: $username" }
      return Err(e.toApiError())
    }

    val profile = response.dataAssertNoErrors.getUserPublicPage?.profile
    val userPage = requireNotNull(profile) {
      "No user found with username $username"
    }

    return Ok(userPage)
  }
}
