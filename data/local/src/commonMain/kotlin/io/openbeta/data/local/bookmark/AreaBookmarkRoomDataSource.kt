package io.openbeta.data.local.bookmark

import androidx.sqlite.SQLiteException
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal class AreaBookmarkRoomDataSource(
  private val areaBookmarkDao: AreaBookmarkDao,
) : AreaBookmarkLocalDataSource {

  override val bookmarks = areaBookmarkDao.getAllAreaBookmarks()
    .map { Ok(it) as ErrorOr<List<AreaBookmark>> }
    .catch { e ->
      log.e(e) { "Error reading area bookmarks from database" }

      emit(Err(Error.DbError.ReadError))
    }

  override fun isAreaBookmarked(id: String) = areaBookmarkDao.isAreaBookmarked(id)
    .map { Ok(it) as ErrorOr<Boolean> }
    .catch { e ->
      log.e(e) { "Error checking db for area bookmark with id: $id" }

      emit(Err(Error.DbError.ReadError))
    }

  override suspend fun putAreaBookmark(bookmark: AreaBookmark) = try {
    areaBookmarkDao.putAreaBookmark(bookmark)

    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing area bookmark with id ${bookmark.id} to database" }

    Err(Error.DbError.WriteError)
  }

  override suspend fun deleteAreaBookmark(id: String) = try {
    areaBookmarkDao.deleteAreaBookmark(id)

    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error deleting area bookmark with id $id to database" }

    Err(Error.DbError.WriteError)
  }
}
