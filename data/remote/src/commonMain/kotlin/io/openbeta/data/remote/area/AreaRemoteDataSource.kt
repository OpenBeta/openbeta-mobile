package io.openbeta.data.remote.area

import io.openbeta.data.remote.AreaMediaQuery
import io.openbeta.data.remote.AreaQuery
import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface AreaRemoteDataSource {

  fun getArea(id: String): Flow<Result<AreaQuery.Area>>

  suspend fun downloadArea(ancestors: List<String>): Result<Unit>

  suspend fun downloadAreaMediaMetadata(
    ancestors: List<String>,
    areaId: String,
  ): Result<List<AreaMediaQuery.Medium>>

  suspend fun updateAreaDescription(
    id: String,
    description: String,
  ): Result<Unit>

  suspend fun updateAreaLocation(
    id: String,
    location: String,
  ): Result<Unit>
}
