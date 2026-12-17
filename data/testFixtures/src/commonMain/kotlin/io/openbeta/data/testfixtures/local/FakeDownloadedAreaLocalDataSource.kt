package io.openbeta.data.testfixtures.local

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.local.download.DownloadedArea
import io.openbeta.data.local.download.DownloadedAreaLocalDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [DownloadedAreaLocalDataSource] that keeps downloaded areas in the order they were added.
 */
class FakeDownloadedAreaLocalDataSource : DownloadedAreaLocalDataSource {

  private val savedDownloadedAreas = MutableStateFlow(emptyList<DownloadedArea>())

  /**
   * Error emitted by every read while set.
   */
  var readError: Error? = null

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  override val downloadedAreas: Flow<ErrorOr<List<DownloadedArea>>> = savedDownloadedAreas.map { downloadedAreas ->
    readError?.let { Err(it) } ?: Ok(downloadedAreas)
  }

  override fun isAnyAreaDownloaded(ids: List<String>): Flow<ErrorOr<Boolean>> =
    savedDownloadedAreas.map { downloadedAreas ->
      readError?.let { Err(it) } ?: Ok(downloadedAreas.any { it.id in ids })
    }

  override suspend fun putDownloadedArea(downloadedArea: DownloadedArea): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedDownloadedAreas.value = savedDownloadedAreas.value.filterNot { it.id == downloadedArea.id } + downloadedArea
    return Ok(Unit)
  }

  override suspend fun deleteDownloadedArea(id: String): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedDownloadedAreas.value = savedDownloadedAreas.value.filterNot { it.id == id }
    return Ok(Unit)
  }
}
