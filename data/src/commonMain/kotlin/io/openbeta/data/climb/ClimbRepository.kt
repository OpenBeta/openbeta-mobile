package io.openbeta.data.climb

import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface ClimbRepository {

  fun getClimb(id: String): Flow<Result<Climb>>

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
