package io.openbeta.data.local.user

import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface UserLocalDataSource {

  val user: Flow<Result<User?>>

  suspend fun setUser(user: User): Result<Unit>

  suspend fun deleteUser(): Result<Unit>
}
