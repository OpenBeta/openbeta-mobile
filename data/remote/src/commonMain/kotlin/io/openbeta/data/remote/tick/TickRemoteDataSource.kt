package io.openbeta.data.remote.tick

import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.UpdateTickMutation
import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

interface TickRemoteDataSource {

  suspend fun addTick(tick: AddTickMutation): ErrorOr<Unit>

  suspend fun updateTick(tickUpdate: UpdateTickMutation): ErrorOr<Unit>

  fun getTicksForUser(userId: String): Flow<ErrorOr<List<TickFragment>>>

  suspend fun getTicksForClimb(climbId: String): ErrorOr<List<TickFragment>>

  /**
   * Deletes tick with the given [tickId].
   *
   * @param tickId id of the tick to be deleted.
   *
   * @return [ErrorOr] indicating whether the deletion was successful or not.
   */
  suspend fun deleteTick(tickId: String): ErrorOr<Unit>

  /**
   * Removes a tick from the local cache.
   *
   * @param tickId id of the tick to be removed from the cache.
   * @param userId id of user that the tick belongs to.
   *
   * @return The removed tick for potential restoration, or null if not found.
   */
  suspend fun removeTickFromCache(
    tickId: String,
    userId: String,
  ): TickFragment?

  /**
   * Restores a tick to the local cache.
   *
   * @param tick the tick to be restored.
   * @param userId id of user that the tick belongs to.
   */
  suspend fun restoreTickToCache(
    tick: TickFragment,
    userId: String,
  )
}
