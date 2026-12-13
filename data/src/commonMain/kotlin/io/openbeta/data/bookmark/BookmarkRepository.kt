package io.openbeta.data.bookmark

import io.openbeta.data.area.Area
import io.openbeta.data.climb.Climb
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Repository for the areas and climbs the user has bookmarked.
 */
interface BookmarkRepository {

  /**
   * Flow of all area and climb bookmarks.
   */
  val bookmarks: Flow<ErrorOr<List<Bookmark>>>

  /**
   * @return true if the area with the given [id] is bookmarked.
   */
  suspend fun isAreaBookmarked(id: String): ErrorOr<Boolean>

  /**
   * Bookmarks the given [area].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun bookmarkArea(area: Area): ErrorOr<Unit>

  /**
   * Removes the bookmark for the area with the given [id].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun removeAreaBookmark(id: String): ErrorOr<Unit>

  /**
   * @return true if the climb with the given [id] is bookmarked.
   */
  suspend fun isClimbBookmarked(id: String): ErrorOr<Boolean>

  /**
   * Bookmarks the given [climb].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun bookmarkClimb(climb: Climb): ErrorOr<Unit>

  /**
   * Removes the bookmark for the climb with the given [id].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun removeClimbBookmark(id: String): ErrorOr<Unit>
}
