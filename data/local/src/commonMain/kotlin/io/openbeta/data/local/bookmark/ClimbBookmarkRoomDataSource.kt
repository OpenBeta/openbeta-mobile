package io.openbeta.data.local.bookmark

import androidx.sqlite.SQLiteException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal class ClimbBookmarkRoomDataSource(
  private val climbBookmarkDao: ClimbBookmarkDao,
) : ClimbBookmarkLocalDataSource {

  override val bookmarks = climbBookmarkDao.getAllClimbBookmarks()
    .map { Result.success(it) as Result<List<ClimbBookmark>> }
    .catch { e ->
      log.e(e) { "Error reading climb bookmarks from database" }

      emit(Result.failure(Error.DbError.ReadError))
    }

  override suspend fun isClimbBookmarked(id: String) = try {
    Result.success(climbBookmarkDao.isClimbBookmarked(id))
  } catch (e: SQLiteException) {
    log.e(e) { "Error checking db for climb bookmark with id: $id" }

    Result.failure(Error.DbError.ReadError)
  }

  override suspend fun putClimbBookmark(bookmark: ClimbBookmark) = try {
    climbBookmarkDao.putClimbBookmark(bookmark)

    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing climb bookmark with id ${bookmark.id} to database" }

    Result.failure(Error.DbError.WriteError)
  }

  override suspend fun deleteClimbBookmark(id: String) = try {
    climbBookmarkDao.deleteClimbBookmark(id)

    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error deleting climb bookmark with id $id to database" }

    Result.failure(Error.DbError.WriteError)
  }
}
