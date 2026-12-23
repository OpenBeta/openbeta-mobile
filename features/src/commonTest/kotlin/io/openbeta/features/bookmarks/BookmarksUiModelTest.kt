package io.openbeta.features.bookmarks

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import io.openbeta.data.bookmark.Bookmark.AreaBookmark
import io.openbeta.data.bookmark.Bookmark.ClimbBookmark
import io.openbeta.data.climb.Type
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.bookmarks.BookmarksUiAction.AreaBookmarkClick
import io.openbeta.features.bookmarks.BookmarksUiAction.BackClick
import io.openbeta.features.bookmarks.BookmarksUiAction.ClimbBookmarkClick
import io.openbeta.features.bookmarks.BookmarksUiAction.DeleteAreaBookmark
import io.openbeta.features.bookmarks.BookmarksUiAction.DeleteClimbBookmark
import io.openbeta.features.bookmarks.BookmarksUiAction.RetryClick
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.testfixtures.FakeBookmarkRepository
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class BookmarksUiModelTest {

  private val areaBookmark = AreaBookmark(
    id = "area",
    name = "Area",
    path = listOf("USA", "Colorado", "Area"),
  )
  private val climbBookmark = ClimbBookmark(
    id = "climb",
    name = "Climb",
    path = listOf("USA", "Colorado"),
    grade = "5.9",
    types = listOf(Type.TRAD),
  )
  private val loaded = BookmarksContent.Loaded(
    areaBookmarks = listOf(areaBookmark),
    climbBookmarks = listOf(climbBookmark),
  )

  private val testDispatcher = UnconfinedTestDispatcher()
  private val bookmarkRepository = FakeBookmarkRepository(listOf(areaBookmark, climbBookmark))
  private var goBackCount = 0
  private val areaNavKeys = mutableListOf<AreaNavKey>()
  private val climbNavKeys = mutableListOf<ClimbNavKey>()
  private val uiModel = BookmarksUiModel(
    navigator = BookmarksNavigator(
      onGoBack = { goBackCount++ },
      onGoToArea = { areaNavKeys += it },
      onGoToClimb = { climbNavKeys += it },
    ),
    bookmarkRepository = bookmarkRepository,
  )

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun bookmarksAreLoadedAfterLoading() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertEquals(BookmarksContent.Loading, awaitItem().content)
      assertEquals(loaded, awaitItem().content)
      expectNoEvents()
    }
  }

  @Test
  fun readErrorShowsError() = runTest(testDispatcher) {
    bookmarkRepository.readError = Error.DbError.ReadError

    uiModel.uiStates().test {
      assertEquals(BookmarksContent.Loading, awaitItem().content)
      assertEquals(BookmarksContent.Error, awaitItem().content)
      expectNoEvents()
    }
  }

  @Test
  fun retryClickReloadsBookmarks() = runTest(testDispatcher) {
    bookmarkRepository.readError = Error.DbError.ReadError

    uiModel.uiStates().test {
      val errorState = awaitContent(BookmarksContent.Error)

      bookmarkRepository.readError = null
      expectNoEvents()

      errorState.onAction(RetryClick)
      awaitContent(loaded)
    }
  }

  @Test
  fun backClickGoesBack() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitContent(loaded).onAction(BackClick)

      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun areaBookmarkClickGoesToArea() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitContent(loaded).onAction(AreaBookmarkClick(areaBookmark))

      val areaNavKey = AreaNavKey(
        id = "area",
        name = "Area",
        path = listOf("USA", "Colorado", "Area"),
      )
      assertEquals(listOf(areaNavKey), areaNavKeys)
    }
  }

  @Test
  fun climbBookmarkClickGoesToClimb() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitContent(loaded).onAction(ClimbBookmarkClick(climbBookmark))

      val climbNavKey = ClimbNavKey(
        id = "climb",
        name = "Climb",
        path = listOf("USA", "Colorado"),
      )
      assertEquals(listOf(climbNavKey), climbNavKeys)
    }
  }

  @Test
  fun deleteAreaBookmarkRemovesArea() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitContent(loaded).onAction(DeleteAreaBookmark("area"))

      assertEquals(loaded.copy(areaBookmarks = emptyList()), awaitItem().content)
    }
  }

  @Test
  fun deleteClimbBookmarkRemovesClimb() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitContent(loaded).onAction(DeleteClimbBookmark("climb"))

      assertEquals(loaded.copy(climbBookmarks = emptyList()), awaitItem().content)
    }
  }

  private suspend fun ReceiveTurbine<BookmarksUiState>.awaitContent(content: BookmarksContent): BookmarksUiState {
    var uiState = awaitItem()
    while (uiState.content != content) {
      uiState = awaitItem()
    }
    return uiState
  }
}
