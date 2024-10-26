package io.openbeta.data.local.bookmark

import androidx.sqlite.SQLiteException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class AreaBookmarkRoomDataSource(
  private val areaBookmarkDao: AreaBookmarkDao,
) : AreaBookmarkLocalDataSource {

  override suspend fun isAreaBookmarked(id: String) = try {
    Result.success(areaBookmarkDao.isAreaBookmarked(id))
  } catch (e: SQLiteException) {
    log.e(e) { "Error checking db for area bookmark with id: $id" }

    Result.failure(Error.DbError.ReadError)
  }

  override suspend fun putAreaBookmark(bookmark: AreaBookmark) = try {
    areaBookmarkDao.putAreaBookmark(bookmark)

    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing area bookmark with id ${bookmark.id} to database" }

    Result.failure(Error.DbError.WriteError)
  }

  override suspend fun deleteAreaBookmark(id: String) = try {
    areaBookmarkDao.deleteAreaBookmark(id)

    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error deleting area bookmark with id $id to database" }

    Result.failure(Error.DbError.WriteError)
  }

  override suspend fun getAllAreaBookmarks() = try {
    Result.success(areaBookmarkDao.getAllAreaBookmarks())
  } catch (e: SQLiteException) {
    log.e(e) { "Error reading area bookmarks from database" }

    Result.failure(Error.DbError.ReadError)
  }
}
