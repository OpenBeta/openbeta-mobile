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
  private val downloadSearchDao: DownloadSearchDao,
) : DownloadedAreaLocalDataSource {

  override val downloadedAreas = downloadedAreaDao.getAllDownloadedAreas()
    .map { downloadedAreas -> Ok(downloadedAreas.withoutSubAreas()) as ErrorOr<List<DownloadedArea>> }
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

  override suspend fun putDownload(
    downloadedAreas: List<DownloadedArea>,
    downloadedClimbs: List<DownloadedClimb>,
  ) = try {
    downloadedAreaDao.putDownload(
      downloadedAreas = downloadedAreas,
      downloadedClimbs = downloadedClimbs,
    )

    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing downloaded areas and climbs to database" }

    Err(Error.DbError.WriteError)
  }

  override suspend fun deleteDownloadedArea(id: String) = try {
    downloadedAreaDao.deleteDownload(id)

    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error deleting downloaded area with id $id from database" }

    Err(Error.DbError.WriteError)
  }

  override suspend fun getDownloadedIds(ids: List<String>) = try {
    Ok(downloadedAreaDao.getDownloadedIds(ids).toSet())
  } catch (e: SQLiteException) {
    log.e(e) { "Error reading downloaded areas and climbs with ids $ids from database" }

    Err(Error.DbError.ReadError)
  }

  override suspend fun searchDownloadedAreas(query: String) = try {
    Ok(downloadSearchDao.searchDownloadedAreas(query))
  } catch (e: SQLiteException) {
    log.e(e) { "Error searching database for downloaded areas" }

    Err(Error.DbError.ReadError)
  }

  override suspend fun searchDownloadedClimbs(query: String) = try {
    Ok(downloadSearchDao.searchDownloadedClimbs(query))
  } catch (e: SQLiteException) {
    log.e(e) { "Error searching database for downloaded climbs" }

    Err(Error.DbError.ReadError)
  }
}
