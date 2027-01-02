package io.openbeta.features.testfixtures

import androidx.paging.PagingData
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.media.Image
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlin.time.Duration

/**
 * In-memory [UserRepository] that starts signed out, with the given [initialUsers].
 */
class FakeUserRepository(
  initialUsers: List<User> = emptyList(),
) : UserRepository {

  /**
   * Users that can be read.
   */
  val users = MutableStateFlow(initialUsers)

  /**
   * Ids of users whose images were requested, oldest first.
   */
  val requestedImageUserIds = mutableListOf<String>()

  /**
   * Error returned by every read while set.
   */
  var readError: Error? = null

  /**
   * Error returned by every profile update while set.
   */
  var writeError: Error? = null

  /**
   * How long every profile update takes.
   */
  var writeDelay: Duration = Duration.ZERO

  override val currentlyLoggedInUser = MutableStateFlow<User?>(null)

  override fun getUserWithId(id: String): Flow<ErrorOr<User>> = users.map { users ->
    readError?.let { Err(it) } ?: Ok(users.first { it.id == id })
  }

  override suspend fun getUserWithUsername(username: String): ErrorOr<User> = error("Not faked")

  override suspend fun setCurrentUser(id: String): ErrorOr<Unit> = error("Not faked")

  override suspend fun setCurrentUser(user: User): ErrorOr<Unit> = error("Not faked")

  override suspend fun updateProfileImage(path: String): ErrorOr<Unit> = error("Not faked")

  override suspend fun updateProfile(
    name: String,
    username: String?,
    bio: String,
  ): ErrorOr<Unit> {
    delay(writeDelay)
    writeError?.let { return Err(it) }
    val user = checkNotNull(currentlyLoggedInUser.value)
    currentlyLoggedInUser.value = user.copy(
      name = name,
      username = username ?: user.username,
      bio = bio,
    )
    return Ok(Unit)
  }

  override suspend fun deleteUser(): ErrorOr<Unit> = error("Not faked")

  override fun getUserImagesPaginated(userId: String): Flow<PagingData<Image>> {
    requestedImageUserIds += userId
    return flowOf(PagingData.empty())
  }
}
