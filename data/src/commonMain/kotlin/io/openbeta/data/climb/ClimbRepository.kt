package io.openbeta.data.climb

import io.openbeta.data.media.Image
import io.openbeta.data.paging.PageSource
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
   * @return a [PageSource] of the images of the climb with the given [climbId].
   */
  fun getImages(climbId: String): PageSource<String, Image>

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
}
