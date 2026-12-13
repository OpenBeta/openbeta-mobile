package io.openbeta.data.local.user

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Local storage for the signed in user.
 */
interface UserLocalDataSource {

  /**
   * Flow of the signed in user, or null if no user is signed in.
   */
  val user: Flow<ErrorOr<User?>>

  /**
   * Saves [user] as the signed in user, replacing any existing user.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setUser(user: User): ErrorOr<Unit>

  /**
   * Deletes the signed in user.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun deleteUser(): ErrorOr<Unit>
}
