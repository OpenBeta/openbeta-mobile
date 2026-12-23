package io.openbeta.data.testfixtures.local

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.local.download.DownloadedArea
import io.openbeta.data.local.download.DownloadedAreaLocalDataSource
import io.openbeta.data.local.download.DownloadedClimb
import io.openbeta.data.local.download.withoutSubAreas
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [DownloadedAreaLocalDataSource] that keeps downloaded areas and climbs in the order they were added.
 */
class FakeDownloadedAreaLocalDataSource : DownloadedAreaLocalDataSource {

  private val savedDownloadedAreas = MutableStateFlow(emptyList<DownloadedArea>())

  /**
   * Flow of all saved climbs.
   */
  val savedDownloadedClimbs = MutableStateFlow(emptyList<DownloadedClimb>())

  /**
   * Error emitted by every read while set.
   */
  var readError: Error? = null

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  override val downloadedAreas: Flow<ErrorOr<List<DownloadedArea>>> = savedDownloadedAreas.map { downloadedAreas ->
    readError?.let { Err(it) } ?: Ok(downloadedAreas.withoutSubAreas())
  }

  override fun isAnyAreaDownloaded(ids: List<String>): Flow<ErrorOr<Boolean>> =
    savedDownloadedAreas.map { downloadedAreas ->
      readError?.let { Err(it) } ?: Ok(downloadedAreas.any { it.id in ids })
    }

  override suspend fun putDownload(
    downloadedAreas: List<DownloadedArea>,
    downloadedClimbs: List<DownloadedClimb>,
  ): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    val areaIds = downloadedAreas.map { it.id }
    val climbIds = downloadedClimbs.map { it.id }
    val replacedIds = downloadedAreas.withoutSubAreas().map { it.id }.toSet()
    savedDownloadedAreas.value = savedDownloadedAreas.value.filterNot { area ->
      area.id in areaIds || area.ancestorIds.any { it in replacedIds }
    } + downloadedAreas
    savedDownloadedClimbs.value = savedDownloadedClimbs.value.filterNot { climb ->
      climb.id in climbIds || climb.ancestorIds.any { it in replacedIds }
    } + downloadedClimbs
    return Ok(Unit)
  }

  override suspend fun deleteDownloadedArea(id: String): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedDownloadedAreas.value = savedDownloadedAreas.value.filterNot { id in it.ancestorIds }
    savedDownloadedClimbs.value = savedDownloadedClimbs.value.filterNot { id in it.ancestorIds }
    return Ok(Unit)
  }

  override suspend fun getDownloadedIds(ids: List<String>): ErrorOr<Set<String>> {
    readError?.let { return Err(it) }
    val downloadedIds = savedDownloadedAreas.value.map { it.id } + savedDownloadedClimbs.value.map { it.id }
    return Ok(downloadedIds.filter { it in ids }.toSet())
  }

  override suspend fun searchDownloadedAreas(query: String): ErrorOr<List<DownloadedArea>> {
    readError?.let { return Err(it) }
    return Ok(
      savedDownloadedAreas.value
        .filter { it.name.contains(other = query, ignoreCase = true) }
        .sortedBy { it.name },
    )
  }

  override suspend fun searchDownloadedClimbs(query: String): ErrorOr<List<DownloadedClimb>> {
    readError?.let { return Err(it) }
    return Ok(
      savedDownloadedClimbs.value
        .filter { it.name.contains(other = query, ignoreCase = true) }
        .sortedBy { it.name },
    )
  }
}
