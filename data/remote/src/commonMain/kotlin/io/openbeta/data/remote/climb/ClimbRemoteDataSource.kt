package io.openbeta.data.remote.climb

import io.openbeta.data.remote.ClimbQuery
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

interface ClimbRemoteDataSource {

  fun getClimb(id: String): Flow<ErrorOr<ClimbQuery.Climb>>

  suspend fun updateClimbDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit>

  suspend fun updateClimbLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit>

  suspend fun updateClimbProtection(
    id: String,
    protection: String,
  ): ErrorOr<Unit>
}
