package io.openbeta.features.bookmarks

import io.openbeta.data.bookmark.Bookmark

internal interface BookmarksActionHandler {

  fun onBackClick() = Unit

  fun onAreaBookmarkClick(bookmark: Bookmark.AreaBookmark) = Unit

  fun onClimbBookmarkClick(bookmark: Bookmark.ClimbBookmark) = Unit

  fun onRetryClick() = Unit
}
