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
   * Flow of whether the climb with the given [id] is bookmarked.
   */
  fun isClimbBookmarked(id: String): Flow<ErrorOr<Boolean>>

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
