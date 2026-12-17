package io.openbeta.data.local.download

internal class FakeDownloadSearchDao(
  private val downloadedAreaDao: FakeDownloadedAreaDao,
) : DownloadSearchDao {

  override suspend fun searchDownloadedAreas(query: String): List<DownloadedArea> {
    downloadedAreaDao.error?.let { throw it }
    return downloadedAreaDao.downloadedAreas.value
      .filter { it.name.contains(other = query, ignoreCase = true) }
      .sortedBy { it.name }
  }

  override suspend fun searchDownloadedClimbs(query: String): List<DownloadedClimb> {
    downloadedAreaDao.error?.let { throw it }
    return downloadedAreaDao.downloadedClimbs.value
      .filter { it.name.contains(other = query, ignoreCase = true) }
      .sortedBy { it.name }
  }
}
