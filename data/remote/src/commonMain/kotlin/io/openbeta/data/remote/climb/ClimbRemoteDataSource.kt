package io.openbeta.data.remote.climb

import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.UpdateClimbDetailsMutation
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
   * Updates the name, types, grade and length of a climb with the given [mutation].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateClimbDetails(mutation: UpdateClimbDetailsMutation): ErrorOr<Unit>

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
   * Updates the pitches of a climb with the given [mutation].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateClimbPitches(mutation: UpdateClimbPitchesMutation): ErrorOr<Unit>

  /**
   * Sets the signed in user's rating of the climb with the given [id] to [rating] stars, from 1 to 4.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun rateClimb(
    id: String,
    rating: Int,
  ): ErrorOr<Unit>

  /**
   * Removes the signed in user's rating of the climb with the given [id].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun removeClimbRating(id: String): ErrorOr<Unit>
}
