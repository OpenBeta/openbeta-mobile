package io.openbeta.features.bookmarks

import androidx.compose.runtime.Immutable
import io.openbeta.data.bookmark.Bookmark.AreaBookmark
import io.openbeta.data.bookmark.Bookmark.ClimbBookmark

@Immutable
internal sealed interface BookmarksViewState {

  data object Loading : BookmarksViewState

  data class Content(
    val areaBookmarks: List<AreaBookmark> = emptyList(),
    val climbBookmarks: List<ClimbBookmark> = emptyList(),
  ) : BookmarksViewState

  data object Error : BookmarksViewState
}
