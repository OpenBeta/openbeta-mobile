package io.openbeta.data.remote.user

import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery
import io.openbeta.util.common.result.ErrorOr

/**
 * Data source for fetching and updating user data on the server.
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

  /**
   * Sets the profile image of the user with the given [id] to the uploaded image at [path].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateProfileImage(
    id: String,
    path: String,
  ): ErrorOr<Unit>
}
