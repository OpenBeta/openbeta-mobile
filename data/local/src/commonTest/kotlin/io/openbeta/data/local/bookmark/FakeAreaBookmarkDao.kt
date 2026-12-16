package io.openbeta.data.local.bookmark

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeAreaBookmarkDao : AreaBookmarkDao {

  private val bookmarks = MutableStateFlow(emptyList<AreaBookmark>())

  var error: Throwable? = null

  override fun isAreaBookmarked(id: String) = bookmarks.map { bookmarks ->
    error?.let { throw it }
    bookmarks.any { it.id == id }
  }

  override suspend fun putAreaBookmark(bookmark: AreaBookmark) {
    error?.let { throw it }
    bookmarks.value = bookmarks.value.filterNot { it.id == bookmark.id } + bookmark
  }

  override suspend fun deleteAreaBookmark(id: String) {
    error?.let { throw it }
    bookmarks.value = bookmarks.value.filterNot { it.id == id }
  }

  override fun getAllAreaBookmarks() = bookmarks.map { bookmarks ->
    error?.let { throw it }
    bookmarks
  }
}
