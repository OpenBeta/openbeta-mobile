package io.openbeta.data.remote.area

import io.openbeta.data.remote.AreaMediaQuery
import io.openbeta.data.remote.AreaQuery
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

interface AreaRemoteDataSource {

  fun getArea(id: String): Flow<ErrorOr<AreaQuery.Area>>

  suspend fun downloadArea(ancestors: List<String>): ErrorOr<Unit>

  suspend fun downloadAreaMediaMetadata(
    ancestors: List<String>,
    areaId: String,
  ): ErrorOr<List<AreaMediaQuery.Medium>>

  suspend fun updateAreaDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit>

  suspend fun updateAreaLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit>
}
