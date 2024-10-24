package io.openbeta.data.user

import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.StateFlow

interface UserRepository {

  val user: StateFlow<User?>

  suspend fun setUser(user: User): Result<Unit>

  suspend fun deleteUser(): Result<Unit>
}
