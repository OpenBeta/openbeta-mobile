package io.openbeta.data.local.download

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeDownloadedAreaDao : DownloadedAreaDao {

  val downloadedAreas = MutableStateFlow(emptyList<DownloadedArea>())

  val downloadedClimbs = MutableStateFlow(emptyList<DownloadedClimb>())

  var error: Throwable? = null

  override fun isAnyAreaDownloaded(ids: List<String>) = downloadedAreas.map { downloadedAreas ->
    error?.let { throw it }
    downloadedAreas.any { it.id in ids }
  }

  override suspend fun putDownloadedAreas(downloadedAreas: List<DownloadedArea>) {
    error?.let { throw it }
    val ids = downloadedAreas.map { it.id }
    this.downloadedAreas.value = this.downloadedAreas.value.filterNot { it.id in ids } + downloadedAreas
  }

  override suspend fun putDownloadedClimbs(downloadedClimbs: List<DownloadedClimb>) {
    error?.let { throw it }
    val ids = downloadedClimbs.map { it.id }
    this.downloadedClimbs.value = this.downloadedClimbs.value.filterNot { it.id in ids } + downloadedClimbs
  }

  override suspend fun deleteDownloadedAreas(id: String) {
    error?.let { throw it }
    downloadedAreas.value = downloadedAreas.value.filterNot { id in it.ancestorIds }
  }

  override suspend fun deleteDownloadedClimbs(id: String) {
    error?.let { throw it }
    downloadedClimbs.value = downloadedClimbs.value.filterNot { id in it.ancestorIds }
  }

  override suspend fun getDownloadedIds(ids: List<String>): List<String> {
    error?.let { throw it }
    return (downloadedAreas.value.map { it.id } + downloadedClimbs.value.map { it.id }).filter { it in ids }
  }

  override fun getAllDownloadedAreas() = downloadedAreas.map { downloadedAreas ->
    error?.let { throw it }
    downloadedAreas
  }
}
