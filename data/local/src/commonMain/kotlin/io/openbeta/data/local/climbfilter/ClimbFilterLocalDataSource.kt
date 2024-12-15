package io.openbeta.data.local.climbfilter

import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface ClimbFilterLocalDataSource {

  val climbFilter: Flow<Result<ClimbFilter?>>

  suspend fun setClimbFilter(climbFilter: ClimbFilter): Result<Unit>

  suspend fun deleteClimbFilter(): Result<Unit>
}
