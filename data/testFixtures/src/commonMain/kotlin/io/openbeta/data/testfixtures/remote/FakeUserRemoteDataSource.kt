package io.openbeta.data.testfixtures.remote

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery
import io.openbeta.data.remote.user.UserRemoteDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr

/**
 * In-memory [UserRemoteDataSource] where users that were not added are not found.
 */
class FakeUserRemoteDataSource : UserRemoteDataSource {

  private val usersById = mutableMapOf<String, ErrorOr<UserQuery.GetUserPublicProfileByUuid>>()
  private val usersByUsername = mutableMapOf<String, ErrorOr<UserByUsernameQuery.Profile>>()

  /**
   * Paths of updated profile images by user id.
   */
  val profileImagePaths = mutableMapOf<String, String>()

  /**
   * Error returned by every update while set.
   */
  var updateError: Error? = null

  /**
   * Sets the [result] returned for the user with the given [id].
   */
  fun setUserById(
    id: String,
    result: ErrorOr<UserQuery.GetUserPublicProfileByUuid>,
  ) {
    usersById[id] = result
  }

  /**
   * Sets the [result] returned for the user with the given [username].
   */
  fun setUserByUsername(
    username: String,
    result: ErrorOr<UserByUsernameQuery.Profile>,
  ) {
    usersByUsername[username] = result
  }

  override suspend fun getUserById(id: String) = usersById[id] ?: Err(Error.HttpError.NotFoundError)

  override suspend fun getUserByUsername(username: String) =
    usersByUsername[username] ?: Err(Error.HttpError.NotFoundError)

  override suspend fun updateProfileImage(
    id: String,
    path: String,
  ): ErrorOr<Unit> {
    updateError?.let { return Err(it) }
    profileImagePaths[id] = path
    return Ok(Unit)
  }
}
