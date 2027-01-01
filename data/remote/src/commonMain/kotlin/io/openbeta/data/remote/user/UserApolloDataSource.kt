package io.openbeta.data.remote.user

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import com.github.michaelbull.result.toResultOr
import io.openbeta.data.remote.UpdateUserAvatarMutation
import io.openbeta.data.remote.UpdateUserProfileMutation
import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery
import io.openbeta.data.remote.cache.watchCacheAndNetwork
import io.openbeta.data.remote.fragment.UserFragment
import io.openbeta.data.remote.toResult
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class UserApolloDataSource(
  private val apolloClient: ApolloClient,
) : UserRemoteDataSource {

  override suspend fun fetchUserById(id: String): ErrorOr<UserFragment> {
    log.i { "Fetching user with id: $id" }

    val query = UserQuery(id)
    val response = apolloClient.query(query).execute()

    response.exception?.let { e ->
      log.e(e) { "Error fetching user with id: $id" }
      return Err(e.toApiError())
    }

    return response.dataAssertNoErrors.getUserPublicProfileByUuid?.userFragment
      .toResultOr { Error.HttpError.NotFoundError }
      .onErr { log.e { "No user found with id $id" } }
  }

  override fun getUserById(id: String): Flow<ErrorOr<UserFragment>> {
    log.i { "Watching user with id: $id" }

    return apolloClient.query(UserQuery(id))
      .watchCacheAndNetwork()
      .map { response ->
        response.toResult()
          .onErr { e -> log.e(e) { "Error watching user with id: $id" } }
          .mapError { it.toApiError() }
          .andThen { data ->
            data.getUserPublicProfileByUuid?.userFragment.toResultOr { Error.HttpError.NotFoundError }
          }
      }
  }

  override suspend fun getUserByUsername(username: String): ErrorOr<UserFragment> {
    log.i { "Fetching user with username: $username" }

    val query = UserByUsernameQuery(username)
    val response = apolloClient.query(query).execute()

    response.exception?.let { e ->
      log.e(e) { "Error fetching user with username: $username" }
      return Err(e.toApiError())
    }

    return response.dataAssertNoErrors.getUserPublicPage?.profile?.userFragment
      .toResultOr { Error.HttpError.NotFoundError }
      .onErr { log.e { "No user found with username $username" } }
  }

  override suspend fun updateProfileImage(
    id: String,
    path: String,
  ): ErrorOr<UserFragment> {
    log.i { "Updating profile image of user with id: $id" }

    val mutation = UpdateUserAvatarMutation(
      userUuid = id,
      avatar = path,
    )

    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error updating profile image of user with id: $id" } }
      .mapError { it.toApiError() }
      .andThen { data -> data.updateUser?.userFragment.toResultOr { Error.HttpError.NotFoundError } }
      .onOk { log.i { "Successfully updated profile image of user with id: $id" } }
  }

  override suspend fun updateProfile(
    id: String,
    name: String,
    username: String?,
    bio: String,
  ): ErrorOr<UserFragment> {
    log.i { "Updating profile of user with id: $id" }

    val mutation = UpdateUserProfileMutation(
      userUuid = id,
      displayName = name,
      bio = bio,
      username = Optional.presentIfNotNull(username),
    )

    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error updating profile of user with id: $id" } }
      .mapError { it.toUsernameError() ?: it.toApiError() }
      .andThen { data -> data.updateUser?.userFragment.toResultOr { Error.HttpError.NotFoundError } }
      .onOk { log.i { "Successfully updated profile of user with id: $id" } }
  }
}
