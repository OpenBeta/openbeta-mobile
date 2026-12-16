package io.openbeta.data.local.bookmark

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeClimbBookmarkDao : ClimbBookmarkDao {

  private val bookmarks = MutableStateFlow(emptyList<ClimbBookmark>())

  var error: Throwable? = null

  override fun isClimbBookmarked(id: String) = bookmarks.map { bookmarks ->
    error?.let { throw it }
    bookmarks.any { it.id == id }
  }

  override suspend fun putClimbBookmark(bookmark: ClimbBookmark) {
    error?.let { throw it }
    bookmarks.value = bookmarks.value.filterNot { it.id == bookmark.id } + bookmark
  }

  override suspend fun deleteClimbBookmark(id: String) {
    error?.let { throw it }
    bookmarks.value = bookmarks.value.filterNot { it.id == id }
  }

  override fun getAllClimbBookmarks() = bookmarks.map { bookmarks ->
    error?.let { throw it }
    bookmarks
  }
}
