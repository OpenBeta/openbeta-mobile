package io.openbeta.data.local.download

import androidx.sqlite.SQLiteException
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal class DownloadedAreaRoomDataSource(
  private val downloadedAreaDao: DownloadedAreaDao,
) : DownloadedAreaLocalDataSource {

  override val downloadedAreas = downloadedAreaDao.getAllDownloadedAreas()
    .map { Ok(it) as ErrorOr<List<DownloadedArea>> }
    .catch { e ->
      log.e(e) { "Error reading downloaded areas from database" }

      emit(Err(Error.DbError.ReadError))
    }

  override fun isAnyAreaDownloaded(ids: List<String>) = downloadedAreaDao.isAnyAreaDownloaded(ids)
    .map { Ok(it) as ErrorOr<Boolean> }
    .catch { e ->
      log.e(e) { "Error checking database for downloaded areas with ids $ids" }

      emit(Err(Error.DbError.ReadError))
    }

  override suspend fun putDownloadedArea(downloadedArea: DownloadedArea) = try {
    downloadedAreaDao.putDownloadedArea(downloadedArea)

    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing downloaded area with id ${downloadedArea.id} to database" }

    Err(Error.DbError.WriteError)
  }

  override suspend fun deleteDownloadedArea(id: String) = try {
    downloadedAreaDao.deleteDownloadedArea(id)

    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error deleting downloaded area with id $id from database" }

    Err(Error.DbError.WriteError)
  }
}
