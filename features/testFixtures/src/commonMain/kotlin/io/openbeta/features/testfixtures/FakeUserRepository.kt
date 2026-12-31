package io.openbeta.features.testfixtures

import androidx.paging.PagingData
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.media.Image
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/**
 * In-memory [UserRepository] that starts signed out, with the given [users].
 */
class FakeUserRepository(
  /**
   * Users that can be read.
   */
  var users: List<User> = emptyList(),
) : UserRepository {

  /**
   * Ids of users whose images were requested, oldest first.
   */
  val requestedImageUserIds = mutableListOf<String>()

  /**
   * Error returned by every read while set.
   */
  var readError: Error? = null

  override val currentlyLoggedInUser = MutableStateFlow<User?>(null)

  override suspend fun getUserWithId(id: String): ErrorOr<User> =
    readError?.let { Err(it) } ?: Ok(users.first { it.id == id })

  override suspend fun getUserWithUsername(username: String): ErrorOr<User> = error("Not faked")

  override suspend fun setCurrentUser(id: String): ErrorOr<Unit> = error("Not faked")

  override suspend fun setCurrentUser(user: User): ErrorOr<Unit> = error("Not faked")

  override suspend fun updateProfileImage(path: String): ErrorOr<Unit> = error("Not faked")

  override suspend fun deleteUser(): ErrorOr<Unit> = error("Not faked")

  override fun getUserImagesPaginated(userId: String): Flow<PagingData<Image>> {
    requestedImageUserIds += userId
    return flowOf(PagingData.empty())
  }
}
