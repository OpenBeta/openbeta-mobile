package io.openbeta.features.testfixtures

import androidx.paging.PagingData
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickRepository
import io.openbeta.data.tick.TickStats
import io.openbeta.data.tick.TickUpdate
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Duration

/**
 * [TickRepository] that returns the [ticks] recorded for a climb and records saved ticks and scheduled deletions.
 */
class FakeTickRepository(
  private val ticks: List<Tick> = emptyList(),
) : TickRepository {

  /**
   * Ticks that were added, oldest first.
   */
  val addedTicks = mutableListOf<TickUpdate>()

  /**
   * Ticks that were updated, oldest first.
   */
  val updatedTicks = mutableListOf<TickUpdate>()

  /**
   * Ids of users whose ticks were requested, oldest first.
   */
  val requestedUserIds = mutableListOf<String>()

  /**
   * Ids of ticks scheduled for deletion, oldest first.
   */
  val scheduledDeletions = mutableListOf<String>()

  /**
   * Results of every tick stats request. Nothing is returned until the first result is emitted.
   */
  val tickStats = MutableSharedFlow<ErrorOr<TickStats>>(replay = 1)

  /**
   * Error returned by every read while set.
   */
  var readError: Error? = null

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  /**
   * How long every write takes.
   */
  var writeDelay: Duration = Duration.ZERO

  override suspend fun getTicksForClimb(climbId: String): ErrorOr<List<Tick>> =
    readError?.let { Err(it) } ?: Ok(ticks.filter { it.climbId == climbId })

  override suspend fun addTick(tickUpdate: TickUpdate): ErrorOr<Unit> = write { addedTicks += tickUpdate }

  override suspend fun updateTick(tickUpdate: TickUpdate): ErrorOr<Unit> = write { updatedTicks += tickUpdate }

  override fun getTicksForUser(
    userId: String,
    scope: CoroutineScope,
  ): Flow<PagingData<Tick>> {
    requestedUserIds += userId
    return flowOf(PagingData.empty())
  }

  override fun getTickStatsForUser(userId: String): Flow<ErrorOr<TickStats>> = tickStats

  override fun scheduleDeletion(
    tickId: String,
    delay: Duration,
  ) {
    scheduledDeletions += tickId
  }

  override fun cancelDeletion(tickId: String) {
    scheduledDeletions -= tickId
  }

  private suspend fun write(block: () -> Unit): ErrorOr<Unit> {
    delay(writeDelay)
    writeError?.let { return Err(it) }
    block()
    return Ok(Unit)
  }
}
