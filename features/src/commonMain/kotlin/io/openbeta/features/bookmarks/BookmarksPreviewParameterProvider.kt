package io.openbeta.features.bookmarks

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.bookmark.Bookmark
import io.openbeta.data.climb.Type

internal class BookmarksPreviewParameterProvider : PreviewParameterProvider<BookmarksViewState> {

  override val values = sequenceOf(
    BookmarksViewState.Loading,
    BookmarksViewState.Content(),
    BookmarksViewState.Content(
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
    BookmarksViewState.Error,
  )
}
