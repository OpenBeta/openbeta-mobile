package io.openbeta.data.local.climbfilter

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

interface ClimbFilterLocalDataSource {

  val climbFilter: Flow<ErrorOr<ClimbFilter?>>

  suspend fun setClimbFilter(climbFilter: ClimbFilter): ErrorOr<Unit>

  suspend fun deleteClimbFilter(): ErrorOr<Unit>
}
