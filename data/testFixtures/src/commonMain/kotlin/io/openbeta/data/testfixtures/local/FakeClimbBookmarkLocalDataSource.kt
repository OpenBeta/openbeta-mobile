package io.openbeta.data.testfixtures.local

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.local.bookmark.ClimbBookmark
import io.openbeta.data.local.bookmark.ClimbBookmarkLocalDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [ClimbBookmarkLocalDataSource] that keeps bookmarks in the order they were added.
 */
class FakeClimbBookmarkLocalDataSource : ClimbBookmarkLocalDataSource {

  private val savedBookmarks = MutableStateFlow(emptyList<ClimbBookmark>())

  /**
   * Error emitted by every read while set.
   */
  var readError: Error? = null

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  override val bookmarks: Flow<ErrorOr<List<ClimbBookmark>>> = savedBookmarks.map { bookmarks ->
    readError?.let { Err(it) } ?: Ok(bookmarks)
  }

  override fun isClimbBookmarked(id: String): Flow<ErrorOr<Boolean>> = savedBookmarks.map { bookmarks ->
    readError?.let { Err(it) } ?: Ok(bookmarks.any { it.id == id })
  }

  override suspend fun putClimbBookmark(bookmark: ClimbBookmark): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedBookmarks.value = savedBookmarks.value.filterNot { it.id == bookmark.id } + bookmark
    return Ok(Unit)
  }

  override suspend fun deleteClimbBookmark(id: String): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedBookmarks.value = savedBookmarks.value.filterNot { it.id == id }
    return Ok(Unit)
  }
}
