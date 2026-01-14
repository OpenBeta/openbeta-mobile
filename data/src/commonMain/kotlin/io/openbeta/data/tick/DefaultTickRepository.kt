package io.openbeta.data.tick

import io.openbeta.data.remote.tick.TickRemoteDataSource
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.util.common.result.map
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultTickRepository(
  private val userRepository: UserRepository,
  private val remoteDataSource: TickRemoteDataSource,
  private val coroutineContext: CoroutineContext,
) : TickRepository {

  private val currentlyLoggedInUser: User
    get() = checkNotNull(userRepository.currentlyLoggedInUser.value)

  override suspend fun addTick(tickUpdate: TickUpdate) = withContext(coroutineContext) {
    val tickMutation = tickUpdate.toAddTickMutation(userId = currentlyLoggedInUser.id)
    remoteDataSource.addTick(tickMutation)
  }

  override suspend fun updateTick(tickUpdate: TickUpdate) = withContext(coroutineContext) {
    val tickMutation = tickUpdate.toUpdateTickMutation(userId = currentlyLoggedInUser.id)
    remoteDataSource.updateTick(tickMutation)
  }

  override fun getTicksForUser(userId: String) = remoteDataSource.getTicksForUser(userId)
    .map { result -> result.map { it.toDomainModels().sortedByDescending { tick -> tick.dateClimbed } } }
    .flowOn(coroutineContext)

  override suspend fun getTicksForClimb(climbId: String) = withContext(coroutineContext) {
    remoteDataSource.getTicksForClimb(climbId)
      .map {
        it.toDomainModels().sortedByDescending { tick -> tick.dateClimbed }
      }
  }
}
