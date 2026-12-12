package io.openbeta.data.user

import androidx.paging.PagingData
import io.openbeta.data.media.Image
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
   * Gets the [User] for the given [id].
   */
  suspend fun getUserWithId(id: String): ErrorOr<User>

  /**
   * Get the [User] for the given [username].
   */
  suspend fun getUserWithUsername(username: String): ErrorOr<User>

  /**
   * Fetches the [User] with the given [id] and saves it as the currently logged in user.
   */
  suspend fun setCurrentUser(id: String): ErrorOr<Unit>

  /**
   * Sets the currently signed in [User].
   *
   * @param user Currently signed in user
   */
  suspend fun setCurrentUser(user: User): ErrorOr<Unit>

  /**
   * Deletes the currently signed in user from local storage.
   */
  suspend fun deleteUser(): ErrorOr<Unit>

  fun getUserImagesPaginated(userId: String): Flow<PagingData<Image>>
}
