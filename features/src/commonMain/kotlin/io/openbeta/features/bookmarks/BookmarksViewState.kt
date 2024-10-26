package io.openbeta.features.bookmarks

import androidx.compose.runtime.Immutable
import io.openbeta.data.bookmark.Bookmark.AreaBookmark
import io.openbeta.data.bookmark.Bookmark.ClimbBookmark
import kotlinx.collections.immutable.ImmutableList

@Immutable
internal sealed interface BookmarksViewState {

  data object Loading : BookmarksViewState

  data class Content(
    val areaBookmarks: ImmutableList<AreaBookmark>,
    val climbBookmarks: ImmutableList<ClimbBookmark>,
  ) : BookmarksViewState

  data object Error : BookmarksViewState
}
