package io.openbeta.data.climbfilter

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.StateFlow

interface ClimbFilterRepository {

  val climbFilter: StateFlow<ClimbFilter>

  suspend fun saveClimbFilter(climbFilter: ClimbFilter): ErrorOr<Unit>

  suspend fun deleteClimbFilter(): ErrorOr<Unit>
}
