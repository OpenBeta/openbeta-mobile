package io.openbeta.data.tick

import androidx.paging.InvalidatingPagingSourceFactory
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import com.github.michaelbull.result.map
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.remote.tick.TickRemoteDataSource
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onSubscription
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.time.Duration

private const val TICK_PAGE_SIZE = 20

internal class DefaultTickRepository(
  private val userRepository: UserRepository,
  private val remoteDataSource: TickRemoteDataSource,
  private val coroutineContext: CoroutineContext,
) : TickRepository {

  private val currentlyLoggedInUser: User
    get() = checkNotNull(userRepository.currentlyLoggedInUser.value)

  private val coroutineScope = CoroutineScope(SupervisorJob() + coroutineContext)

  private val pendingDeletions = mutableMapOf<String, Job>()
  private val hiddenTickIds = MutableStateFlow(emptySet<String>())
  private val ticksChanged = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

  override suspend fun addTick(tickUpdate: TickUpdate) = withContext(coroutineContext) {
    val tickMutation = tickUpdate.toAddTickMutation(userId = currentlyLoggedInUser.id)
    remoteDataSource.addTick(tickMutation)
      .onOk { ticksChanged.tryEmit(Unit) }
  }

  override suspend fun updateTick(tickUpdate: TickUpdate) = withContext(coroutineContext) {
    val tickMutation = tickUpdate.toUpdateTickMutation(userId = currentlyLoggedInUser.id)
    remoteDataSource.updateTick(tickMutation)
      .onOk { ticksChanged.tryEmit(Unit) }
  }

  override fun getTicksForUser(
    userId: String,
    scope: CoroutineScope,
  ): Flow<PagingData<Tick>> {
    val pagingSourceFactory = InvalidatingPagingSourceFactory {
      TickPagingSource(
        userId = userId,
        remoteDataSource = remoteDataSource,
      )
    }
    ticksChanged.onEach { pagingSourceFactory.invalidate() }
      .launchIn(scope)

    return Pager(
      config = PagingConfig(pageSize = TICK_PAGE_SIZE),
      pagingSourceFactory = pagingSourceFactory,
    ).flow
      .flowOn(coroutineContext)
      .cachedIn(scope)
      .combine(hiddenTickIds) { ticks, hiddenIds -> ticks.filter { tick -> tick.id !in hiddenIds } }
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  override fun getTickStatsForUser(userId: String): Flow<ErrorOr<TickStats>> = ticksChanged
    .onSubscription { emit(Unit) }
    .mapLatest { remoteDataSource.getTickDatesForUser(userId) }
    .combine(hiddenTickIds) { result, hiddenIds ->
      result.map { ticks -> ticks.filter { it._id !in hiddenIds }.toTickStats() }
    }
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

    pendingDeletions.remove(tickId)?.cancel()
    hiddenTickIds.update { it + tickId }

    pendingDeletions[tickId] = coroutineScope.launch {
      delay(delay)

      log.d { "Executing deletion for tick $tickId" }
      remoteDataSource.deleteTick(tickId)
        .onOk { log.i { "Successfully deleted tick $tickId" } }
        .onErr { hiddenTickIds.update { ids -> ids - tickId } }
      pendingDeletions.remove(tickId)
    }
  }

  override fun cancelDeletion(tickId: String) {
    log.i { "Cancelling deletion for tick $tickId" }

    val pendingDeletion = pendingDeletions.remove(tickId) ?: return
    pendingDeletion.cancel()
    hiddenTickIds.update { it - tickId }
  }
}
