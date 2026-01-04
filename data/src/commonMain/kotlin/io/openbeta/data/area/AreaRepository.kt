package io.openbeta.data.area

import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface AreaRepository {

  fun getArea(id: String): Flow<Result<Area>>

  suspend fun downloadArea(ancestors: List<String>): Result<Unit>

  suspend fun updateAreaDescription(
    id: String,
    description: String,
  ): Result<Unit>

  suspend fun updateAreaLocation(
    id: String,
    location: String,
  ): Result<Unit>
}
