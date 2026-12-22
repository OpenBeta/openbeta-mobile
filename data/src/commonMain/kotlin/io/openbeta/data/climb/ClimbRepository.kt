package io.openbeta.data.climb

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Repository for fetching and editing [Climb]s.
 */
interface ClimbRepository {

  /**
   * @return a [Flow] of the [Climb] with the given [id].
   */
  fun getClimb(id: String): Flow<ErrorOr<Climb>>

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
   * Adds [climb] to the area with the given [areaId] and refreshes the area so that it lists the new climb. The area
   * must not have any sub-areas.
   *
   * @return an [ErrorOr] with the id of the added climb.
   */
  suspend fun addClimb(
    areaId: String,
    climb: NewClimb,
  ): ErrorOr<String>
}
