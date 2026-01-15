package io.openbeta.features.bookmarks

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.bookmark.Bookmark
import io.openbeta.data.climb.Type
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.collections.immutable.persistentListOf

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
      areaBookmarks = persistentListOf(
        Bookmark.AreaBookmark(
          id = "1",
          name = "Atlantis",
          path = persistentListOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis"),
        ),
        Bookmark.AreaBookmark(
          id = "1",
          name = "Lower Devil's Canyon",
          path = persistentListOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Lower Devils Canyon"),
        ),
      ),
      climbBookmarks = persistentListOf(
        Bookmark.ClimbBookmark(
          id = "1",
          name = "Water Wings",
          path = persistentListOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis", "Kitty Pool"),
          grade = "5.8",
          types = persistentListOf(Type.SPORT),
        ),
        Bookmark.ClimbBookmark(
          id = "1",
          name = "For Some Reason",
          path = persistentListOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis", "Kitty Pool"),
          grade = "5.7+",
          types = persistentListOf(Type.TRAD),
        ),
      ),
    ),
    BookmarksViewState.Error,
  )
}
