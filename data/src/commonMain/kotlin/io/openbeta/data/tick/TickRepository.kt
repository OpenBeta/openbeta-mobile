package io.openbeta.data.tick

import androidx.paging.PagingData
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Repository for fetching, recording, updating and deleting [Tick]s.
 */
interface TickRepository {

  /**
   * Records a new tick for the signed in user from [tickUpdate].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun addTick(tickUpdate: TickUpdate): ErrorOr<Unit>

  /**
   * Updates the existing tick with the id in [tickUpdate].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateTick(tickUpdate: TickUpdate): ErrorOr<Unit>

  /**
   * @return a [Flow] of pages of the ticks recorded by the user with the given [userId], most recent first, cached in
   * [scope]. Ticks scheduled for deletion are left out, and the pages reload when a tick is added or updated.
   */
  fun getTicksForUser(
    userId: String,
    scope: CoroutineScope,
  ): Flow<PagingData<Tick>>

  /**
   * @return a [Flow] of statistics about all ticks recorded by the user with the given [userId]. Ticks scheduled for
   * deletion are left out, and the statistics reload when a tick is added or updated.
   */
  fun getTickStatsForUser(userId: String): Flow<ErrorOr<TickStats>>

  /**
   * @return the ticks recorded by all users for the climb with the given [climbId], most recent first.
   */
  suspend fun getTicksForClimb(climbId: String): ErrorOr<List<Tick>>

  /**
   * Schedules a tick for deletion with a delay. The tick is hidden from [getTicksForUser] immediately, but the actual
   * deletion is propagated to the server after the specified [delay] unless cancelled via [cancelDeletion].
   *
   * @param tickId The ID of the tick to delete.
   * @param delay The delay before the actual deletion is propagated to the server.
   */
  fun scheduleDeletion(
    tickId: String,
    delay: Duration = DEFAULT_DELETION_DELAY,
  )

  /**
   * Cancels a pending deletion and shows the tick in [getTicksForUser] again.
   *
   * @param tickId The ID of the tick to restore.
   */
  fun cancelDeletion(tickId: String)

  companion object {

    /**
     * Default delay before a scheduled deletion is executed. This provides a window for the user to undo the deletion.
     */
    val DEFAULT_DELETION_DELAY = 5.seconds
  }
}
