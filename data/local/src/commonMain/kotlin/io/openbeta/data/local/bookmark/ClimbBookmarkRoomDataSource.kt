package io.openbeta.data.local.bookmark

import androidx.sqlite.SQLiteException
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal class ClimbBookmarkRoomDataSource(
  private val climbBookmarkDao: ClimbBookmarkDao,
) : ClimbBookmarkLocalDataSource {

  override val bookmarks = climbBookmarkDao.getAllClimbBookmarks()
    .map { Ok(it) as ErrorOr<List<ClimbBookmark>> }
    .catch { e ->
      log.e(e) { "Error reading climb bookmarks from database" }

      emit(Err(Error.DbError.ReadError))
    }

  override fun isClimbBookmarked(id: String) = climbBookmarkDao.isClimbBookmarked(id)
    .map { Ok(it) as ErrorOr<Boolean> }
    .catch { e ->
      log.e(e) { "Error checking db for climb bookmark with id: $id" }

      emit(Err(Error.DbError.ReadError))
    }

  override suspend fun putClimbBookmark(bookmark: ClimbBookmark) = try {
    climbBookmarkDao.putClimbBookmark(bookmark)

    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing climb bookmark with id ${bookmark.id} to database" }

    Err(Error.DbError.WriteError)
  }

  override suspend fun deleteClimbBookmark(id: String) = try {
    climbBookmarkDao.deleteClimbBookmark(id)

    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error deleting climb bookmark with id $id to database" }

    Err(Error.DbError.WriteError)
  }
}
