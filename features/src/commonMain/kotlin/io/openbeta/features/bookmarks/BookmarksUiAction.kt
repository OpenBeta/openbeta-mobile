package io.openbeta.features.bookmarks

import io.openbeta.data.bookmark.Bookmark
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface BookmarksUiAction : UiAction {

  data object BackClick : BookmarksUiAction

  data class AreaBookmarkClick(val bookmark: Bookmark.AreaBookmark) : BookmarksUiAction

  data class ClimbBookmarkClick(val bookmark: Bookmark.ClimbBookmark) : BookmarksUiAction

  data class DeleteAreaBookmark(val id: String) : BookmarksUiAction

  data class DeleteClimbBookmark(val id: String) : BookmarksUiAction

  data object RetryClick : BookmarksUiAction
}
