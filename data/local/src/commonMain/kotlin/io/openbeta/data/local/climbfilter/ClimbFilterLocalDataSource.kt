package io.openbeta.data.local.climbfilter

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Local storage for the climb filter the user has set.
 */
interface ClimbFilterLocalDataSource {

  /**
   * Flow of the saved climb filter, or null if none is saved.
   */
  val climbFilter: Flow<ErrorOr<ClimbFilter?>>

  /**
   * Saves [climbFilter], replacing any existing filter.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setClimbFilter(climbFilter: ClimbFilter): ErrorOr<Unit>

  /**
   * Deletes the saved climb filter.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun deleteClimbFilter(): ErrorOr<Unit>
}
