package io.openbeta.data.remote.user

import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery
import io.openbeta.util.common.result.ErrorOr

/**
 * Data source for fetching user data from the server.
 */
interface UserRemoteDataSource {

  /**
   * Fetches the user object with the given [id] from the server.
   *
   * @return an [ErrorOr] with the user.
   */
  suspend fun getUserById(id: String): ErrorOr<UserQuery.GetUserPublicProfileByUuid>

  /**
   * Get the user object for the given [username].
   *
   * @return an [ErrorOr] with the user.
   */
  suspend fun getUserByUsername(username: String): ErrorOr<UserByUsernameQuery.Profile>
}
