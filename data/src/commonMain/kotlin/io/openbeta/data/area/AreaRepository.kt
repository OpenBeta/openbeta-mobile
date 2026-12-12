package io.openbeta.data.area

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

interface AreaRepository {

  fun getArea(id: String): Flow<ErrorOr<Area>>

  suspend fun updateAreaDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit>

  suspend fun updateAreaLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit>
}
