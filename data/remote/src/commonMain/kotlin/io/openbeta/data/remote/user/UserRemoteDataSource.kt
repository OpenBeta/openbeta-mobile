package io.openbeta.data.remote.user

import io.openbeta.data.remote.fragment.UserFragment
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Data source for fetching and updating user data on the server.
 */
interface UserRemoteDataSource {

  /**
   * Fetches the user object with the given [id] from the server.
   *
   * @return an [ErrorOr] with the user.
   */
  suspend fun fetchUserById(id: String): ErrorOr<UserFragment>

  /**
   * @return a [Flow] of the user object with the given [id], which emits again when the user is updated.
   */
  fun getUserById(id: String): Flow<ErrorOr<UserFragment>>

  /**
   * Get the user object for the given [username].
   *
   * @return an [ErrorOr] with the user.
   */
  suspend fun getUserByUsername(username: String): ErrorOr<UserFragment>

  /**
   * Sets the profile image of the user with the given [id] to the uploaded image at [path].
   *
   * @return an [ErrorOr] with the updated user.
   */
  suspend fun updateProfileImage(
    id: String,
    path: String,
  ): ErrorOr<UserFragment>

  /**
   * Sets the display [name], [username] and [bio] of the user with the given [id]. The saved username is kept if
   * [username] is null.
   *
   * @return an [ErrorOr] with the updated user, or an [Error.UsernameError] if the server rejected the username.
   */
  suspend fun updateProfile(
    id: String,
    name: String,
    username: String?,
    bio: String,
  ): ErrorOr<UserFragment>
}
