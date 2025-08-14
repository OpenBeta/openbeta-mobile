package io.openbeta.data.area

import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface AreaRepository {

  suspend fun isAreaDownloaded(
    id: String,
    ancestors: List<String>,
  ): Result<Boolean>

  fun isAreaDownloadedFlow(
    id: String,
    ancestors: List<String>,
  ): Flow<Result<Boolean>>

  suspend fun getArea(id: String): Result<Area>

  suspend fun downloadArea(
    id: String,
    ancestors: List<String>,
  ): Result<Unit>
}
