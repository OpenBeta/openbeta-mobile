package io.openbeta.data.remote.tick

import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.UpdateTickMutation
import io.openbeta.data.remote.UserTickDatesQuery
import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.util.common.result.ErrorOr

/**
 * Remote source for fetching, recording, updating and deleting ticks.
 */
interface TickRemoteDataSource {

  /**
   * Records a new tick.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun addTick(tick: AddTickMutation): ErrorOr<Unit>

  /**
   * Updates an existing tick.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateTick(tickUpdate: UpdateTickMutation): ErrorOr<Unit>

  /**
   * @return at most [limit] of the ticks recorded by the user with the given [userId], most recent first, skipping the
   * first [offset].
   */
  suspend fun getTicksForUser(
    userId: String,
    offset: Int,
    limit: Int,
  ): ErrorOr<List<TickFragment>>

  /**
   * @return the dates of all ticks recorded by the user with the given [userId], most recent first.
   */
  suspend fun getTickDatesForUser(userId: String): ErrorOr<List<UserTickDatesQuery.UserTick>>

  /**
   * @return the ticks for the climb with the given [climbId].
   */
  suspend fun getTicksForClimb(climbId: String): ErrorOr<List<TickFragment>>

  /**
   * Deletes tick with the given [tickId].
   *
   * @param tickId id of the tick to be deleted.
   *
   * @return [ErrorOr] indicating whether the deletion was successful or not.
   */
  suspend fun deleteTick(tickId: String): ErrorOr<Unit>
}
