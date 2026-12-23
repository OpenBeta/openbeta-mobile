package io.openbeta.features.testfixtures

import androidx.paging.PagingData
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickRepository
import io.openbeta.data.tick.TickUpdate
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration

/**
 * [TickRepository] that returns the [ticks] recorded for a climb.
 */
class FakeTickRepository(
  private val ticks: List<Tick> = emptyList(),
) : TickRepository {

  /**
   * Error returned by every read while set.
   */
  var readError: Error? = null

  override suspend fun getTicksForClimb(climbId: String): ErrorOr<List<Tick>> =
    readError?.let { Err(it) } ?: Ok(ticks.filter { it.climbId == climbId })

  override suspend fun addTick(tickUpdate: TickUpdate): ErrorOr<Unit> = error("Not faked")

  override suspend fun updateTick(tickUpdate: TickUpdate): ErrorOr<Unit> = error("Not faked")

  override fun getTicksForUser(
    userId: String,
    scope: CoroutineScope,
  ): Flow<PagingData<Tick>> = error("Not faked")

  override fun scheduleDeletion(
    tickId: String,
    delay: Duration,
  ): Unit = error("Not faked")

  override fun cancelDeletion(tickId: String): Unit = error("Not faked")
}
