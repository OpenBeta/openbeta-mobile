package io.openbeta.data.local.area

import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface DownloadedAreasLocalDataSource {

  val downloadedAreas: Flow<Result<List<DownloadedArea>>>

  suspend fun isAreaDownloaded(
    id: String,
    ancestors: List<String>,
  ): Result<Boolean>

  fun isAreaDownloadedFlow(
    id: String,
    ancestors: List<String>,
  ): Flow<Result<Boolean>>

  suspend fun putDownloadedArea(downloadedArea: DownloadedArea): Result<Unit>

  suspend fun deleteDownloadedArea(id: String): Result<Unit>
}
