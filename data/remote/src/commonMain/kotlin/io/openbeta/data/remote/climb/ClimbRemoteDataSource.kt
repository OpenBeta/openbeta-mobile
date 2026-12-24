package io.openbeta.data.remote.climb

import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.UpdateClimbPitchesMutation
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Remote source for fetching and editing climbs.
 */
interface ClimbRemoteDataSource {

  /**
   * @return a [Flow] of the climb with the given [id].
   */
  fun getClimb(id: String): Flow<ErrorOr<ClimbQuery.Climb>>

  /**
   * Sets the general description of the climb with the given [id] to [description].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateClimbDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit>

  /**
   * Sets the location description of the climb with the given [id] to [location].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateClimbLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit>

  /**
   * Sets the protection description of the climb with the given [id] to [protection].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateClimbProtection(
    id: String,
    protection: String,
  ): ErrorOr<Unit>

  /**
   * Updates the general description and pitches of a climb with the given [mutation].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateClimbPitches(mutation: UpdateClimbPitchesMutation): ErrorOr<Unit>
}
