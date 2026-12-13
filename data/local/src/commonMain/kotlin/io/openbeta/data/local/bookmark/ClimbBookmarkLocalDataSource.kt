package io.openbeta.data.local.bookmark

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Local storage for bookmarked climbs.
 */
interface ClimbBookmarkLocalDataSource {

  /**
   * Flow of all bookmarked climbs.
   */
  val bookmarks: Flow<ErrorOr<List<ClimbBookmark>>>

  /**
   * @return true if the climb with the given [id] is bookmarked.
   */
  suspend fun isClimbBookmarked(id: String): ErrorOr<Boolean>

  /**
   * Saves [bookmark], replacing any existing bookmark for the same climb.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun putClimbBookmark(bookmark: ClimbBookmark): ErrorOr<Unit>

  /**
   * Deletes the bookmark for the climb with the given [id].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun deleteClimbBookmark(id: String): ErrorOr<Unit>
}
