package io.openbeta.data.local.area

import androidx.sqlite.SQLiteException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal class DownloadedAreasRoomDataSource(
  private val downloadedAreaDao: DownloadedAreaDao,
) : DownloadedAreasLocalDataSource {

  override val downloadedAreas = downloadedAreaDao.getAllDownloadedAreas()
    .map { Result.success(it) as Result<List<DownloadedArea>> }
    .catch { e ->
      log.e(e) { "Error reading downloaded areas from database" }

      emit(Result.failure(Error.DbError.ReadError))
    }

  override suspend fun isAreaDownloaded(
    id: String,
    ancestors: List<String>,
  ) = try {
    val isDownloaded = downloadedAreaDao.isAreaDownloaded(
      id = id,
      ancestors = ancestors,
    )
    Result.success(isDownloaded)
  } catch (e: SQLiteException) {
    log.e(e) { "Error checking database for downloaded area with id $id" }

    Result.failure(Error.DbError.ReadError)
  }

  override fun isAreaDownloadedFlow(
    id: String,
    ancestors: List<String>,
  ) = downloadedAreaDao.isAreaDownloadedFlow(
    id = id,
    ancestors = ancestors,
  ).map { Result.success(it) as Result<Boolean> }
    .catch { e ->
      log.e(e) { "Error checking database for downloaded area with id $id" }

      emit(Result.failure(Error.DbError.ReadError))
    }

  override suspend fun putDownloadedArea(downloadedArea: DownloadedArea) = try {
    downloadedAreaDao.putDownloadedArea(downloadedArea)

    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing downloaded area with id ${downloadedArea.id} to database" }

    Result.failure(Error.DbError.WriteError)
  }

  override suspend fun deleteDownloadedArea(id: String) = try {
    downloadedAreaDao.deleteDownloadedArea(id)

    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error deleting downloaded area with id $id from database" }

    Result.failure(Error.DbError.WriteError)
  }
}
