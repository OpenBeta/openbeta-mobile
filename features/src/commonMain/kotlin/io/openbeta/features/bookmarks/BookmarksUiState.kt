package io.openbeta.features.bookmarks

import io.openbeta.data.bookmark.Bookmark.AreaBookmark
import io.openbeta.data.bookmark.Bookmark.ClimbBookmark
import io.openbeta.ui.common.uimodel.UiState

internal data class BookmarksUiState(
  val content: BookmarksContent,
  val onAction: (BookmarksUiAction) -> Unit,
) : UiState

internal sealed interface BookmarksContent {

  data object Loading : BookmarksContent

  data class Loaded(
    val areaBookmarks: List<AreaBookmark> = emptyList(),
    val climbBookmarks: List<ClimbBookmark> = emptyList(),
  ) : BookmarksContent

  data object Error : BookmarksContent
}
