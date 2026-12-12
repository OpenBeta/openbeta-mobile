package io.openbeta.data.local.user

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

interface UserLocalDataSource {

  val user: Flow<ErrorOr<User?>>

  suspend fun setUser(user: User): ErrorOr<Unit>

  suspend fun deleteUser(): ErrorOr<Unit>
}
