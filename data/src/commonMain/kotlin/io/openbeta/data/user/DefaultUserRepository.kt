package io.openbeta.data.user

import io.openbeta.data.local.user.UserLocalDataSource
import io.openbeta.util.common.result.getOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultUserRepository(
  private val dataSource: UserLocalDataSource,
  private val coroutineContext: CoroutineContext,
) : UserRepository {

  private val coroutineScope = CoroutineScope(coroutineContext)

  override val user = dataSource.user
    .flowOn(coroutineContext)
    .map {
      it.getOrNull()?.toDomainModel()
    }
    .stateIn(
      initialValue = null,
      scope = coroutineScope,
      started = SharingStarted.Eagerly,
    )

  override suspend fun deleteUser() = withContext(coroutineContext) {
    dataSource.deleteUser()
  }

  override suspend fun setUser(user: User) = withContext(coroutineContext) {
    dataSource.setUser(user.toLocalModel())
  }
}
