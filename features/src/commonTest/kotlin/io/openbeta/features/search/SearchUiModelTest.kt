package io.openbeta.features.search

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SearchBarValue
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import io.openbeta.data.search.AreaSearchResult
import io.openbeta.data.search.ClimbSearchResult
import io.openbeta.data.search.SearchResults
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.search.SearchUiAction.AreaFilterClick
import io.openbeta.features.search.SearchUiAction.AreaSearchResultClick
import io.openbeta.features.search.SearchUiAction.BackClick
import io.openbeta.features.search.SearchUiAction.ClearClick
import io.openbeta.features.search.SearchUiAction.ClimbFilterClick
import io.openbeta.features.search.SearchUiAction.ClimbSearchResultClick
import io.openbeta.features.search.SearchUiAction.RetryClick
import io.openbeta.features.search.SearchUiAction.Search
import io.openbeta.features.search.SearchUiAction.SearchHistoryEntryClick
import io.openbeta.features.testfixtures.FakeNetworkMonitor
import io.openbeta.features.testfixtures.FakeSearchHistoryRepository
import io.openbeta.features.testfixtures.FakeSearchService
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.network.NetworkState
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalMaterial3Api::class)
class SearchUiModelTest {

  private val areaResult = AreaSearchResult(
    id = "area",
    name = "Area",
    pathTokens = listOf("USA", "Area"),
    totalClimbs = 1,
  )
  private val climbResult = ClimbSearchResult(
    id = "climb",
    name = "Climb",
    path = listOf("USA", "Area"),
    grade = "5.9",
    type = "sport",
  )
  private val history = SearchContent.ShowingHistory(listOf("eldorado"))
  private val results = SearchContent.ShowingResults(
    areaSearchResults = listOf(areaResult),
    climbSearchResults = listOf(climbResult),
  )

  private val testDispatcher = UnconfinedTestDispatcher()
  private val searchService = FakeSearchService(
    SearchResults(
      areaSearchResults = listOf(areaResult),
      climbSearchResults = listOf(climbResult),
    ),
  )
  private val searchHistoryRepository = FakeSearchHistoryRepository(listOf("eldorado", " "))
  private val networkMonitor = FakeNetworkMonitor()
  private val areaNavKeys = mutableListOf<AreaNavKey>()
  private val climbNavKeys = mutableListOf<ClimbNavKey>()
  private val uiModel = SearchUiModel(
    navigator = SearchNavigator(
      onGoToArea = { areaNavKeys += it },
      onGoToClimb = { climbNavKeys += it },
    ),
    searchService = searchService,
    searchHistoryRepository = searchHistoryRepository,
    networkMonitor = networkMonitor,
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
  fun searchHistoryIsShownWithoutQuery() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val uiState = awaitItem()

      assertEquals(history, uiState.content)
      assertFalse(uiState.loading)
      assertFalse(uiState.showOfflineBanner)
    }
  }

  @Test
  fun offlineBannerIsShownWhileOffline() = runTest(testDispatcher) {
    networkMonitor.networkState.value = NetworkState.OFFLINE

    uiModel.uiStates().test {
      assertTrue(awaitItem().showOfflineBanner)
    }
  }

  @Test
  fun resultsAreShownAfterLoading() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().query.setTextAndPlaceCursorAtEnd("climb")

      awaitState { it.loading && it.content == history }
      awaitState { !it.loading && it.content == results }
    }
  }

  @Test
  fun networkErrorShowsNetworkError() = runTest(testDispatcher) {
    searchService.error = Error.Network

    uiModel.uiStates().test {
      awaitItem().query.setTextAndPlaceCursorAtEnd("climb")

      awaitState { it.content == SearchContent.NetworkError }
    }
  }

  @Test
  fun otherErrorShowsUnknownError() = runTest(testDispatcher) {
    searchService.error = Error.HttpError.ServerError

    uiModel.uiStates().test {
      awaitItem().query.setTextAndPlaceCursorAtEnd("climb")

      awaitState { it.content == SearchContent.UnknownError }
    }
  }

  @Test
  fun retryClickSearchesAgain() = runTest(testDispatcher) {
    searchService.error = Error.Network

    uiModel.uiStates().test {
      awaitItem().query.setTextAndPlaceCursorAtEnd("climb")
      val errorState = awaitState { it.content == SearchContent.NetworkError }

      searchService.error = null
      errorState.onAction(RetryClick)

      awaitState { it.content == results }
    }
  }

  @Test
  fun filterClicksToggleFilters() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitResults().onAction(AreaFilterClick)
      awaitState { it.content == results.copy(areaFilterSelected = false) }.onAction(ClimbFilterClick)
      awaitState {
        it.content == results.copy(
          areaFilterSelected = false,
          climbFilterSelected = false,
        )
      }.onAction(AreaFilterClick)
      awaitState { it.content == results.copy(climbFilterSelected = false) }
    }
  }

  @Test
  fun clearClickClearsQueryAndResetsFilters() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitResults().onAction(AreaFilterClick)
      awaitState { it.content == results.copy(areaFilterSelected = false) }.onAction(ClearClick)

      val clearedState = awaitState { it.content == history }
      assertEquals("", clearedState.query.text.toString())

      clearedState.query.setTextAndPlaceCursorAtEnd("climb")
      awaitState { it.content == results }
    }
  }

  @Test
  fun areaSearchResultClickGoesToAreaAndSavesQuery() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitResults().onAction(AreaSearchResultClick("area"))

      assertEquals(
        listOf(
          AreaNavKey(
            id = "area",
            name = "Area",
            path = listOf("USA", "Area"),
          ),
        ),
        areaNavKeys,
      )
      searchHistoryRepository.searchHistory.first { "climb" in it }
    }
  }

  @Test
  fun climbSearchResultClickGoesToClimbAndSavesQuery() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitResults().onAction(ClimbSearchResultClick("climb"))

      assertEquals(
        listOf(
          ClimbNavKey(
            id = "climb",
            name = "Climb",
            path = listOf("USA", "Area"),
          ),
        ),
        climbNavKeys,
      )
      searchHistoryRepository.searchHistory.first { "climb" in it }
    }
  }

  @Test
  fun searchSavesQuery() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(Search("climb"))

      awaitState { it.content == SearchContent.ShowingHistory(listOf("eldorado", "climb")) }
    }
  }

  @Test
  fun searchHistoryEntryClickSearchesForEntry() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(SearchHistoryEntryClick("eldorado"))

      assertEquals("eldorado", awaitState { it.content == results }.query.text.toString())
    }
  }

  @Test
  fun backClickCollapsesSearchBarAndClearsQuery() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val uiState = awaitResults()
      uiState.searchBarState.snapTo(1f)
      awaitState { it.searchBarState.currentValue == SearchBarValue.Expanded }.onAction(BackClick)

      val collapsedState = awaitState { it.content == history }
      assertEquals(SearchBarValue.Collapsed, collapsedState.searchBarState.currentValue)
      assertEquals("", collapsedState.query.text.toString())
    }
  }

  private suspend fun ReceiveTurbine<SearchUiState>.awaitResults(): SearchUiState {
    awaitItem().query.setTextAndPlaceCursorAtEnd("climb")
    return awaitState { it.content == results }
  }
}
