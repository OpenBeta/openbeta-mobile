package io.openbeta.features.bookmarks

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.bookmark.Bookmark
import io.openbeta.data.climb.Type
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.collections.immutable.emptyList

@PreviewLightDark
@Composable
private fun BookmarksPreview(
  @PreviewParameter(BookmarksPreviewParameterProvider::class) viewState: BookmarksViewState,
) = OpenBetaTheme {
  BookmarksScaffold(
    viewState = viewState,
    onUiAction = { },
  )
}

private class BookmarksPreviewParameterProvider : PreviewParameterProvider<BookmarksViewState> {

  override val values = sequenceOf(
    BookmarksViewState.Loading,
    BookmarksViewState.Content(),
    BookmarksViewState.Content(
      areaBookmarks = emptyList(
        Bookmark.AreaBookmark(
          id = "1",
          name = "Atlantis",
          path = emptyList("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis"),
        ),
        Bookmark.AreaBookmark(
          id = "1",
          name = "Lower Devil's Canyon",
          path = emptyList("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Lower Devils Canyon"),
        ),
      ),
      climbBookmarks = emptyList(
        Bookmark.ClimbBookmark(
          id = "1",
          name = "Water Wings",
          path = emptyList("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis", "Kitty Pool"),
          grade = "5.8",
          types = emptyList(Type.SPORT),
        ),
        Bookmark.ClimbBookmark(
          id = "1",
          name = "For Some Reason",
          path = emptyList("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis", "Kitty Pool"),
          grade = "5.7+",
          types = emptyList(Type.TRAD),
        ),
      ),
    ),
    BookmarksViewState.Error,
  )
}
