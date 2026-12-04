package io.openbeta.data.tick

import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.data.remote.tick.TickRemoteDataSource
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.map
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.time.Duration

internal class DefaultTickRepository(
  private val userRepository: UserRepository,
  private val remoteDataSource: TickRemoteDataSource,
  private val coroutineContext: CoroutineContext,
) : TickRepository {

  private val currentlyLoggedInUser: User
    get() = checkNotNull(userRepository.currentlyLoggedInUser.value)

  private val coroutineScope = CoroutineScope(SupervisorJob() + coroutineContext)

  // Map of tickId to pending deletion
  private val pendingDeletions = mutableMapOf<String, PendingDeletion>()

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
      .map { it.toDomainModels().sortedByDescending { tick -> tick.dateClimbed } }
  }

  override fun scheduleDeletion(
    tickId: String,
    delay: Duration,
  ) {
    log.i { "Scheduling deletion for tick $tickId with delay $delay" }

    // Cancel any existing deletion job for this tick
    pendingDeletions[tickId]?.job?.cancel()

    coroutineScope.launch {
      // Eagerly remove from cache so UI can react immediately
      val removedTick = remoteDataSource.removeTickFromCache(
        tickId = tickId,
        userId = currentlyLoggedInUser.id,
      )

      if (removedTick == null) {
        log.w { "Attempted to schedule deletion for tick $tickId but it was not found in cache" }
        return@launch
      }

      // Schedule the actual backend deletion
      val deletionJob = launch {
        delay(delay)

        log.d { "Executing deletion for tick $tickId" }
        remoteDataSource.deleteTick(tickId)
          .onSuccess {
            pendingDeletions.remove(tickId)

            log.i { "Successfully deleted tick $tickId" }
          }
          .onFailure {
            remoteDataSource.restoreTickToCache(
              tick = removedTick,
              userId = currentlyLoggedInUser.id,
            )
            pendingDeletions.remove(tickId)
          }
      }

      pendingDeletions[tickId] = PendingDeletion(
        tick = removedTick,
        job = deletionJob,
      )
    }
  }

  override fun cancelDeletion(tickId: String) {
    log.i { "Cancelling deletion for tick $tickId" }

    val pendingDeletion = pendingDeletions.remove(tickId) ?: return
    pendingDeletion.job.cancel()

    coroutineScope.launch {
      remoteDataSource.restoreTickToCache(
        tick = pendingDeletion.tick,
        userId = currentlyLoggedInUser.id,
      )

      log.i { "Successfully cancelled deletion of tick $tickId." }
    }
  }
}

private data class PendingDeletion(
  val tick: TickFragment,
  val job: Job,
)
