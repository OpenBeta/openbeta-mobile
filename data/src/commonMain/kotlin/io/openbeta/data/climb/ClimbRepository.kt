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
   * Sets the [name], [types], [grade], [length] in meters and [boltCount] of the climb with the given [id]. The saved
   * grade, length or bolt count is kept if [grade], [length] or [boltCount] is null.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  @Suppress("detekt:LongParameterList")
  suspend fun updateClimbDetails(
    id: String,
    name: String,
    types: List<Type>,
    grade: String?,
    length: Int?,
    boltCount: Int?,
  ): ErrorOr<Unit>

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
   * Replaces the pitches of the climb with the given [climbId] with [pitches]. Pitches without an id are added.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateClimbPitches(
    climbId: String,
    pitches: List<Pitch>,
  ): ErrorOr<Unit>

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
