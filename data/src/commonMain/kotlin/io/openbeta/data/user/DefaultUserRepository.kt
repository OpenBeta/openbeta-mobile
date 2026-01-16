package io.openbeta.data.user

import androidx.paging.Pager
import androidx.paging.PagingConfig
import io.openbeta.data.local.user.UserLocalDataSource
import io.openbeta.data.remote.user.UserRemoteDataSource
import io.openbeta.util.common.result.flatMap
import io.openbeta.util.common.result.getOrNull
import io.openbeta.util.common.result.map
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultUserRepository(
  private val localDataSource: UserLocalDataSource,
  private val remoteDataSource: UserRemoteDataSource,
  private val coroutineContext: CoroutineContext,
  private val userImagePagingSourceFactory: UserImagePagingSourceFactory,
) : UserRepository {

  private val pagingConfig = PagingConfig(
    pageSize = 20,
    enablePlaceholders = false,
  )
  private val coroutineScope = CoroutineScope(coroutineContext)

  override val currentlyLoggedInUser = localDataSource.user
    .flowOn(coroutineContext)
    .map { it.getOrNull()?.toDomainModel() }
    .stateIn(
      initialValue = null,
      scope = coroutineScope,
      started = SharingStarted.Eagerly,
    )

  override suspend fun setCurrentUser(id: String) = withContext(coroutineContext) {
    getUserWithId(id)
      .flatMap { setCurrentUser(it) }
  }

  override suspend fun getUserWithId(id: String) = withContext(coroutineContext) {
    remoteDataSource.getUserById(id)
      .map { it.toDomainModel() }
  }

  override suspend fun getUserWithUsername(username: String) = withContext(coroutineContext) {
    remoteDataSource.getUserByUsername(username)
      .map { it.toDomainModel() }
  }

  override suspend fun deleteUser() = withContext(coroutineContext) {
    localDataSource.deleteUser()
  }

  override suspend fun setCurrentUser(user: User) = withContext(coroutineContext) {
    localDataSource.setUser(user.toLocalModel())
  }

  override fun getUserImagesPaginated(userId: String) = Pager(
    config = pagingConfig,
    pagingSourceFactory = {
      userImagePagingSourceFactory.createPagingSource(userId = userId)
    },
  ).flow
    .flowOn(coroutineContext)
}
