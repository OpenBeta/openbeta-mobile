package io.openbeta.features.bookmarks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.fold
import io.openbeta.data.bookmark.Bookmark
import io.openbeta.data.bookmark.Bookmark.AreaBookmark
import io.openbeta.data.bookmark.Bookmark.ClimbBookmark
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.features.bookmarks.BookmarksUiAction.AreaBookmarkClick
import io.openbeta.features.bookmarks.BookmarksUiAction.BackClick
import io.openbeta.features.bookmarks.BookmarksUiAction.ClimbBookmarkClick
import io.openbeta.features.bookmarks.BookmarksUiAction.DeleteAreaBookmark
import io.openbeta.features.bookmarks.BookmarksUiAction.DeleteClimbBookmark
import io.openbeta.features.bookmarks.BookmarksUiAction.RetryClick
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.launch

internal class BookmarksUiModel(
  private val navigator: BookmarksNavigator,
  private val bookmarkRepository: BookmarkRepository,
) : UiModel<BookmarksUiState> {

  @Composable
  override fun produceState(): BookmarksUiState {
    val scope = retainCoroutineScope()
    var content by retain { mutableStateOf<BookmarksContent>(BookmarksContent.Loading) }
    var retryCount by retain { mutableIntStateOf(0) }

    LaunchedEffect(retryCount) {
      bookmarkRepository.bookmarks.collect { result -> content = result.toBookmarks() }
    }

    return BookmarksUiState(
      content = content,
      onAction = { action ->
        log.i { "Ui Action: $action" }

        scope.launch {
          when (action) {
            BackClick -> navigator.goBack()
            is AreaBookmarkClick -> navigator.goToArea(
              id = action.bookmark.id,
              name = action.bookmark.name,
              path = action.bookmark.path,
            )
            is ClimbBookmarkClick -> navigator.goToClimb(
              id = action.bookmark.id,
              name = action.bookmark.name,
              path = action.bookmark.path,
            )
            is DeleteAreaBookmark -> bookmarkRepository.removeAreaBookmark(action.id)
            is DeleteClimbBookmark -> bookmarkRepository.removeClimbBookmark(action.id)
            RetryClick -> {
              content = BookmarksContent.Loading
              retryCount++
            }
          }
        }
      },
    )
  }
}

private fun ErrorOr<List<Bookmark>>.toBookmarks(): BookmarksContent = fold(
  success = { bookmarks ->
    BookmarksContent.Loaded(
      areaBookmarks = bookmarks.filterIsInstance<AreaBookmark>(),
      climbBookmarks = bookmarks.filterIsInstance<ClimbBookmark>(),
    )
  },
  failure = { BookmarksContent.Error },
)
