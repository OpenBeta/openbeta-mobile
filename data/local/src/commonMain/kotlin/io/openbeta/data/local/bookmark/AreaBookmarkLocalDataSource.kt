package io.openbeta.data.local.bookmark

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Local storage for bookmarked areas.
 */
interface AreaBookmarkLocalDataSource {

  /**
   * Flow of all bookmarked areas.
   */
  val bookmarks: Flow<ErrorOr<List<AreaBookmark>>>

  /**
   * @return true if the area with the given [id] is bookmarked.
   */
  suspend fun isAreaBookmarked(id: String): ErrorOr<Boolean>

  /**
   * Saves [bookmark], replacing any existing bookmark for the same area.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun putAreaBookmark(bookmark: AreaBookmark): ErrorOr<Unit>

  /**
   * Deletes the bookmark for the area with the given [id].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun deleteAreaBookmark(id: String): ErrorOr<Unit>
}
