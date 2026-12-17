package io.openbeta.data.local.download

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeDownloadedAreaDao : DownloadedAreaDao {

  private val downloadedAreas = MutableStateFlow(emptyList<DownloadedArea>())

  var error: Throwable? = null

  override fun isAnyAreaDownloaded(ids: List<String>) = downloadedAreas.map { downloadedAreas ->
    error?.let { throw it }
    downloadedAreas.any { it.id in ids }
  }

  override suspend fun putDownloadedArea(downloadedArea: DownloadedArea) {
    error?.let { throw it }
    downloadedAreas.value = downloadedAreas.value.filterNot { it.id == downloadedArea.id } + downloadedArea
  }

  override suspend fun deleteDownloadedArea(id: String) {
    error?.let { throw it }
    downloadedAreas.value = downloadedAreas.value.filterNot { it.id == id }
  }

  override fun getAllDownloadedAreas() = downloadedAreas.map { downloadedAreas ->
    error?.let { throw it }
    downloadedAreas
  }
}
