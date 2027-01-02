package io.openbeta.data.user

import androidx.paging.PagingData
import io.openbeta.data.media.Image
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Repository for fetching [User]s and setting the signed in [User].
 */
interface UserRepository {

  /**
   * [StateFlow] of the currently signed in user. The value will be null if no user is signed in.
   */
  val currentlyLoggedInUser: StateFlow<User?>

  /**
   * @return a [Flow] of the [User] with the given [id].
   */
  fun getUserWithId(id: String): Flow<ErrorOr<User>>

  /**
   * Get the [User] for the given [username].
   *
   * @return an [ErrorOr] with the user.
   */
  suspend fun getUserWithUsername(username: String): ErrorOr<User>

  /**
   * Fetches the [User] with the given [id] and saves it as the currently logged in user.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setCurrentUser(id: String): ErrorOr<Unit>

  /**
   * Sets the currently signed in [User].
   *
   * @param user Currently signed in user
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setCurrentUser(user: User): ErrorOr<Unit>

  /**
   * Sets the profile image of the currently signed in user to the uploaded image at [path].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateProfileImage(path: String): ErrorOr<Unit>

  /**
   * Sets the display [name], [username] and [bio] of the currently signed in user. The saved username is kept if
   * [username] is null.
   *
   * @return an [ErrorOr] indicating whether the operation was successful, with an [Error.UsernameError] if the username
   * was rejected.
   */
  suspend fun updateProfile(
    name: String,
    username: String?,
    bio: String,
  ): ErrorOr<Unit>

  /**
   * Deletes the currently signed in user from local storage.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun deleteUser(): ErrorOr<Unit>

  /**
   * @return a [Flow] of pages of the images uploaded by the user with the given [userId].
   */
  fun getUserImagesPaginated(userId: String): Flow<PagingData<Image>>
}
