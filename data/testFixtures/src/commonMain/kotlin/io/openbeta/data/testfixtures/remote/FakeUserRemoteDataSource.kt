package io.openbeta.data.testfixtures.remote

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.fragment.UserFragment
import io.openbeta.data.remote.user.UserRemoteDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.flow

/**
 * In-memory [UserRemoteDataSource] where users that were not added are not found.
 */
class FakeUserRemoteDataSource : UserRemoteDataSource {

  private val usersById = mutableMapOf<String, ErrorOr<UserFragment>>()
  private val usersByUsername = mutableMapOf<String, ErrorOr<UserFragment>>()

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
    result: ErrorOr<UserFragment>,
  ) {
    usersById[id] = result
  }

  /**
   * Sets the [result] returned for the user with the given [username].
   */
  fun setUserByUsername(
    username: String,
    result: ErrorOr<UserFragment>,
  ) {
    usersByUsername[username] = result
  }

  override suspend fun fetchUserById(id: String) = usersById[id] ?: Err(Error.HttpError.NotFoundError)

  override fun getUserById(id: String) = flow { emit(fetchUserById(id)) }

  override suspend fun getUserByUsername(username: String) =
    usersByUsername[username] ?: Err(Error.HttpError.NotFoundError)

  override suspend fun updateProfileImage(
    id: String,
    path: String,
  ): ErrorOr<UserFragment> {
    updateError?.let { return Err(it) }
    profileImagePaths[id] = path
    return Ok(
      userFragment(
        userUuid = id,
        avatar = path,
      ),
    )
  }

  override suspend fun updateProfile(
    id: String,
    name: String,
    username: String?,
    bio: String,
  ): ErrorOr<UserFragment> {
    updateError?.let { return Err(it) }
    return Ok(
      userFragment(
        userUuid = id,
        username = username ?: "username",
        displayName = name,
        bio = bio,
      ),
    )
  }
}
