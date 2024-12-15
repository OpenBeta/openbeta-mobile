package io.openbeta.data.climbfilter

import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.StateFlow

interface ClimbFilterRepository {

  val climbFilter: StateFlow<ClimbFilter>

  suspend fun saveClimbFilter(climbFilter: ClimbFilter): Result<Unit>

  suspend fun deleteClimbFilter(): Result<Unit>
}
