package io.openbeta.features.bookmarks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.fold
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
import io.openbeta.ui.common.uimodel.collectAsRetainedStateWithLifecycle
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch

internal class BookmarksUiModel(
  private val navigator: BookmarksNavigator,
  private val bookmarkRepository: BookmarkRepository,
) : UiModel<BookmarksUiState> {

  @Composable
  override fun produceState(): BookmarksUiState {
    val scope = retainCoroutineScope()
    var retryCount by retain { mutableIntStateOf(0) }
    val bookmarksResult by collectAsRetainedStateWithLifecycle(
      retryCount,
      initialValue = null,
    ) {
      bookmarkRepository.bookmarks
    }

    val content = bookmarksResult?.fold(
      success = { bookmarks ->
        BookmarksContent.Loaded(
          areaBookmarks = bookmarks.filterIsInstance<AreaBookmark>(),
          climbBookmarks = bookmarks.filterIsInstance<ClimbBookmark>(),
        )
      },
      failure = { BookmarksContent.Error },
    ) ?: BookmarksContent.Loading

    return BookmarksUiState(
      content = content,
      onAction = { action ->
        log.i { "Ui Action: $action" }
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

          is DeleteAreaBookmark -> scope.launch { bookmarkRepository.removeAreaBookmark(action.id) }
          is DeleteClimbBookmark -> scope.launch { bookmarkRepository.removeClimbBookmark(action.id) }
          RetryClick -> retryCount++
        }
      },
    )
  }
}
