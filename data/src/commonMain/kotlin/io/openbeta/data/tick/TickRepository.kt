package io.openbeta.data.tick

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

interface TickRepository {

  suspend fun addTick(tickUpdate: TickUpdate): ErrorOr<Unit>

  suspend fun updateTick(tickUpdate: TickUpdate): ErrorOr<Unit>

  fun getTicksForUser(userId: String): Flow<ErrorOr<List<Tick>>>

  suspend fun getTicksForClimb(climbId: String): ErrorOr<List<Tick>>

  /**
   * Schedules a tick for deletion with a delay. The tick removed from the cache optimistically, but the actual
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
   * Cancels a pending deletion and restores the tick to the cache.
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
