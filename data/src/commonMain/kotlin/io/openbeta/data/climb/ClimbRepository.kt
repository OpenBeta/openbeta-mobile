package io.openbeta.data.climb

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

interface ClimbRepository {

  fun getClimb(id: String): Flow<ErrorOr<Climb>>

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
