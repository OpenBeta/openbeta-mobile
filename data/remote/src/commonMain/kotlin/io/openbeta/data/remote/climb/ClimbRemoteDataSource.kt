package io.openbeta.data.remote.climb

import io.openbeta.data.remote.ClimbQuery
import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface ClimbRemoteDataSource {

  fun getClimb(id: String): Flow<Result<ClimbQuery.Climb>>

  suspend fun updateClimbDescription(
    id: String,
    description: String,
  ): Result<Unit>

  suspend fun updateClimbLocation(
    id: String,
    location: String,
  ): Result<Unit>

  suspend fun updateClimbProtection(
    id: String,
    protection: String,
  ): Result<Unit>
}
