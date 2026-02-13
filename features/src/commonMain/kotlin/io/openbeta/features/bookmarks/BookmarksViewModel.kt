package io.openbeta.features.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.bookmark.Bookmark
import io.openbeta.data.bookmark.Bookmark.AreaBookmark
import io.openbeta.data.bookmark.Bookmark.ClimbBookmark
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.bookmarks.BookmarksUiAction.AreaBookmarkClick
import io.openbeta.features.bookmarks.BookmarksUiAction.BackClick
import io.openbeta.features.bookmarks.BookmarksUiAction.ClimbBookmarkClick
import io.openbeta.features.bookmarks.BookmarksUiAction.DeleteAreaBookmark
import io.openbeta.features.bookmarks.BookmarksUiAction.DeleteClimbBookmark
import io.openbeta.features.bookmarks.BookmarksUiAction.RetryClick
import io.openbeta.features.bookmarks.BookmarksViewState.Content
import io.openbeta.features.bookmarks.BookmarksViewState.Error
import io.openbeta.features.bookmarks.BookmarksViewState.Loading
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.navigation.Navigator
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class BookmarksViewModel(
  private val bookmarksRepository: BookmarkRepository,
  private val navigator: Navigator,
) : ViewModel() {

  private val _viewState = MutableStateFlow<BookmarksViewState>(Loading)
  val viewState = _viewState.asStateFlow()

  private var bookmarksJob: Job? = null

  init {
    observeBookmarks()
  }

  private fun observeBookmarks() {
    bookmarksJob?.cancel()
    bookmarksJob = bookmarksRepository.bookmarks
      .onEach(::onBookmarkResults)
      .launchIn(viewModelScope)
  }

  private fun onBookmarkResults(result: Result<List<Bookmark>>) = result.onSuccess(::onFetchBookmarksSuccess)
    .onFailure { onFetchBookmarksFailure() }

  private fun onFetchBookmarksSuccess(bookmarks: List<Bookmark>) = _viewState.update {
    Content(
      areaBookmarks = bookmarks.filterIsInstance<AreaBookmark>().toImmutableList(),
      climbBookmarks = bookmarks.filterIsInstance<ClimbBookmark>().toImmutableList(),
    )
  }

  private fun onFetchBookmarksFailure() = _viewState.update { Error }

  fun onUiAction(action: BookmarksUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      BackClick -> onBackClick()
      is AreaBookmarkClick -> onAreaBookmarkClick(action.bookmark)
      is ClimbBookmarkClick -> onClimbBookmarkClick(action.bookmark)
      is DeleteAreaBookmark -> onDeleteAreaBookmark(action.id)
      is DeleteClimbBookmark -> onDeleteClimbBookmark(action.id)
      RetryClick -> onRetryClick()
    }
  }

  private fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onAreaBookmarkClick(bookmark: AreaBookmark) {
    val screen = AreaScreen(
      id = bookmark.id,
      name = bookmark.name,
      path = bookmark.path,
    )
    viewModelScope.launch { navigator.navigate(screen) }
  }

  private fun onClimbBookmarkClick(bookmark: ClimbBookmark) {
    val screen = ClimbScreen(
      id = bookmark.id,
      name = bookmark.name,
      path = bookmark.path,
    )
    viewModelScope.launch { navigator.navigate(screen) }
  }

  private fun onDeleteAreaBookmark(id: String) = viewModelScope.launch {
    bookmarksRepository.removeAreaBookmark(id)
  }

  private fun onDeleteClimbBookmark(id: String) = viewModelScope.launch {
    bookmarksRepository.removeClimbBookmark(id)
  }

  private fun onRetryClick() {
    _viewState.update { Loading }
    observeBookmarks()
  }
}
