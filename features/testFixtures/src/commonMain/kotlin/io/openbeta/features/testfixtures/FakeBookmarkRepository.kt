package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.area.Area
import io.openbeta.data.bookmark.Bookmark
import io.openbeta.data.bookmark.Bookmark.AreaBookmark
import io.openbeta.data.bookmark.Bookmark.ClimbBookmark
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climb.Climb
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [BookmarkRepository] that starts with [initialBookmarks].
 */
class FakeBookmarkRepository(
  initialBookmarks: List<Bookmark> = emptyList(),
) : BookmarkRepository {

  private val savedBookmarks = MutableStateFlow(initialBookmarks)

  /**
   * Error emitted by every read while set.
   */
  var readError: Error? = null

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  override val bookmarks: Flow<ErrorOr<List<Bookmark>>> = read { it }

  override fun isAreaBookmarked(id: String) = read { bookmarks ->
    bookmarks.any { it is AreaBookmark && it.id == id }
  }

  override suspend fun bookmarkArea(area: Area): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedBookmarks.value += AreaBookmark(
      id = area.id,
      name = area.name,
      path = area.path,
    )
    return Ok(Unit)
  }

  override suspend fun removeAreaBookmark(id: String): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedBookmarks.value = savedBookmarks.value.filterNot { it is AreaBookmark && it.id == id }
    return Ok(Unit)
  }

  override fun isClimbBookmarked(id: String) = read { bookmarks ->
    bookmarks.any { it is ClimbBookmark && it.id == id }
  }

  override suspend fun bookmarkClimb(climb: Climb): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedBookmarks.value += ClimbBookmark(
      id = climb.id,
      name = climb.name,
      path = climb.pathTokens,
      grade = climb.grade,
      types = climb.types,
    )
    return Ok(Unit)
  }

  override suspend fun removeClimbBookmark(id: String): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedBookmarks.value = savedBookmarks.value.filterNot { it is ClimbBookmark && it.id == id }
    return Ok(Unit)
  }

  private fun <T> read(transform: (List<Bookmark>) -> T): Flow<ErrorOr<T>> = savedBookmarks.map { bookmarks ->
    readError?.let { Err(it) } ?: Ok(transform(bookmarks))
  }
}
