package io.openbeta.data.climbfilter

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.StateFlow

/**
 * Repository for the [ClimbFilter] the user has set.
 */
interface ClimbFilterRepository {

  /**
   * The current [ClimbFilter], or a default [ClimbFilter] that shows all climbs if none has been saved.
   */
  val climbFilter: StateFlow<ClimbFilter>

  /**
   * Saves [climbFilter] as the current filter.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun saveClimbFilter(climbFilter: ClimbFilter): ErrorOr<Unit>

  /**
   * Deletes the saved filter.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun deleteClimbFilter(): ErrorOr<Unit>
}
