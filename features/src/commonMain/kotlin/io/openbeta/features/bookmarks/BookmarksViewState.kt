package io.openbeta.features.bookmarks

import androidx.compose.runtime.Immutable
import io.openbeta.data.bookmark.Bookmark.AreaBookmark
import io.openbeta.data.bookmark.Bookmark.ClimbBookmark
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal sealed interface BookmarksViewState {

  data object Loading : BookmarksViewState

  data class Content(
    val areaBookmarks: ImmutableList<AreaBookmark> = persistentListOf(),
    val climbBookmarks: ImmutableList<ClimbBookmark> = persistentListOf(),
  ) : BookmarksViewState

  data object Error : BookmarksViewState
}
