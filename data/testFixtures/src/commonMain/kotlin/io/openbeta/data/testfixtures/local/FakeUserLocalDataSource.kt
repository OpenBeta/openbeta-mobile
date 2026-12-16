package io.openbeta.data.testfixtures.local

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.local.user.User
import io.openbeta.data.local.user.UserLocalDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [UserLocalDataSource] that has no user until one is set.
 */
class FakeUserLocalDataSource : UserLocalDataSource {

  private val savedUser = MutableStateFlow<User?>(null)

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  override val user: Flow<ErrorOr<User?>> = savedUser.map { Ok(it) }

  override suspend fun setUser(user: User): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedUser.value = user
    return Ok(Unit)
  }

  override suspend fun deleteUser(): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedUser.value = null
    return Ok(Unit)
  }
}
