package io.openbeta.features.bookmarks

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.bookmark.Bookmark
import io.openbeta.data.climb.Type

internal class BookmarksPreviewParameterProvider : PreviewParameterProvider<BookmarksUiState> {

  override val values: Sequence<BookmarksUiState> = sequenceOf(
    BookmarksContent.Loading,
    BookmarksContent.Loaded(),
    BookmarksContent.Loaded(
      areaBookmarks = listOf(
        Bookmark.AreaBookmark(
          id = "1",
          name = "Atlantis",
          path = listOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis"),
        ),
        Bookmark.AreaBookmark(
          id = "1",
          name = "Lower Devil's Canyon",
          path = listOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Lower Devils Canyon"),
        ),
      ),
      climbBookmarks = listOf(
        Bookmark.ClimbBookmark(
          id = "1",
          name = "Water Wings",
          path = listOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis", "Kitty Pool"),
          grade = "5.8",
          types = listOf(Type.SPORT),
        ),
        Bookmark.ClimbBookmark(
          id = "1",
          name = "For Some Reason",
          path = listOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis", "Kitty Pool"),
          grade = "5.7+",
          types = listOf(Type.TRAD),
        ),
      ),
    ),
    BookmarksContent.Error,
  ).map { content -> BookmarksUiState(content = content, onAction = {}) }
}
