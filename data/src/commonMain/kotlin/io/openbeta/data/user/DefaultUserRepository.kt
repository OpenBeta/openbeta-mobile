package io.openbeta.data.user

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.get
import com.github.michaelbull.result.map
import io.openbeta.data.local.user.UserLocalDataSource
import io.openbeta.data.remote.user.UserRemoteDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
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
    .map { it.get()?.toDomainModel() }
    .stateIn(
      initialValue = null,
      scope = coroutineScope,
      started = SharingStarted.Eagerly,
    )

  override suspend fun setCurrentUser(id: String) = withContext(coroutineContext) {
    remoteDataSource.fetchUserById(id)
      .andThen { setCurrentUser(it.toDomainModel()) }
  }

  override fun getUserWithId(id: String) = remoteDataSource.getUserById(id)
    .map { result -> result.map { it.toDomainModel() } }
    .flowOn(coroutineContext)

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

  override suspend fun updateProfileImage(path: String): ErrorOr<Unit> = withContext(coroutineContext) {
    val user = currentlyLoggedInUser.value ?: return@withContext Err(Error.HttpError.ForbiddenError)

    remoteDataSource.updateProfileImage(
      id = user.id,
      path = path,
    ).andThen { setCurrentUser(it.toDomainModel()) }
  }

  override suspend fun updateProfile(
    name: String,
    username: String?,
    bio: String,
  ): ErrorOr<Unit> = withContext(coroutineContext) {
    val user = currentlyLoggedInUser.value ?: return@withContext Err(Error.HttpError.ForbiddenError)

    remoteDataSource.updateProfile(
      id = user.id,
      name = name,
      username = username,
      bio = bio,
    ).andThen { setCurrentUser(it.toDomainModel()) }
  }

  override fun getUserImagesPaginated(userId: String) = Pager(
    config = pagingConfig,
    pagingSourceFactory = {
      userImagePagingSourceFactory.createPagingSource(userId = userId)
    },
  ).flow
    .flowOn(coroutineContext)
}
