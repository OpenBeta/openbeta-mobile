package io.openbeta.features.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.michaelbull.result.fold
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.search.SearchHistoryRepository
import io.openbeta.data.search.SearchService
import io.openbeta.featureflags.FeatureFlag
import io.openbeta.features.search.SearchUiAction.AreaFilterClick
import io.openbeta.features.search.SearchUiAction.AreaSearchResultClick
import io.openbeta.features.search.SearchUiAction.BackClick
import io.openbeta.features.search.SearchUiAction.ClearClick
import io.openbeta.features.search.SearchUiAction.ClimbFilterClick
import io.openbeta.features.search.SearchUiAction.ClimbSearchResultClick
import io.openbeta.features.search.SearchUiAction.RetryClick
import io.openbeta.features.search.SearchUiAction.Search
import io.openbeta.features.search.SearchUiAction.SearchHistoryEntryClick
import io.openbeta.network.NetworkMonitor
import io.openbeta.network.NetworkState
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.collectAsRetainedStateWithLifecycle
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private val SEARCH_DEBOUNCE = 200.milliseconds

internal class SearchUiModel(
  private val navigator: SearchNavigator,
  private val searchService: SearchService,
  private val searchHistoryRepository: SearchHistoryRepository,
  private val networkMonitor: NetworkMonitor,
  private val featureFlagRepository: FeatureFlagRepository,
) : UiModel<SearchUiState> {

  @OptIn(
    FlowPreview::class,
    ExperimentalCoroutinesApi::class,
    ExperimentalMaterial3Api::class,
  )
  @Suppress("detekt:CyclomaticComplexMethod")
  @Composable
  override fun produceState(): SearchUiState {
    val scope = retainCoroutineScope()
    val animationScope = rememberCoroutineScope()
    val searchBarState = rememberSearchBarState()
    val searchQuery = retain { TextFieldState() }
    val searchHistory by searchHistoryRepository.searchHistory.collectAsStateWithLifecycle()
    val networkState by networkMonitor.networkState.collectAsStateWithLifecycle()
    var retryCount by retain { mutableIntStateOf(0) }
    var areaFilterSelected by retain { mutableStateOf(true) }
    var climbFilterSelected by retain { mutableStateOf(true) }

    LaunchedEffect(searchBarState.currentValue) {
      if (searchBarState.currentValue == SearchBarValue.Collapsed) {
        searchQuery.clearText()
        areaFilterSelected = true
        climbFilterSelected = true
      }
    }
    val search by collectAsRetainedStateWithLifecycle(
      retryCount,
      initialValue = null,
    ) {
      snapshotFlow { searchQuery.text.toString() }
        .debounce(SEARCH_DEBOUNCE)
        .mapLatest { query -> if (query.isBlank()) null else query to searchService.search(query) }
    }

    val query = searchQuery.text.toString()
    val content = search?.second?.takeIf { query.isNotBlank() }?.fold(
      success = { results ->
        SearchContent.ShowingResults(
          areaSearchResults = results.areaSearchResults,
          climbSearchResults = results.climbSearchResults,
          areaFilterSelected = areaFilterSelected,
          climbFilterSelected = climbFilterSelected,
        )
      },
      failure = ::errorContent,
    ) ?: SearchContent.ShowingHistory(searchHistory = searchHistory.filter { it.isNotBlank() })

    return SearchUiState(
      searchBarState = searchBarState,
      query = searchQuery,
      loading = query.isNotBlank() && search?.first != query,
      showOfflineBanner = featureFlagRepository.isFlagEnabled(FeatureFlag.AreaDownload) &&
        networkState == NetworkState.OFFLINE,
      content = content,
      onAction = { action ->
        log.i { "Ui Action: ${action::class.simpleName.orEmpty()}" }
        when (action) {
          AreaFilterClick -> areaFilterSelected = !areaFilterSelected
          ClimbFilterClick -> climbFilterSelected = !climbFilterSelected
          is AreaSearchResultClick -> {
            goToAreaSearchResult(
              content = content,
              id = action.id,
            )
            scope.launch { saveSearchQuery(query) }
          }

          is ClimbSearchResultClick -> {
            goToClimbSearchResult(
              content = content,
              id = action.id,
            )
            scope.launch { saveSearchQuery(query) }
          }

          BackClick -> animationScope.launch { searchBarState.animateToCollapsed() }
          ClearClick -> {
            searchQuery.clearText()
            areaFilterSelected = true
            climbFilterSelected = true
          }

          is Search -> scope.launch { saveSearchQuery(action.query) }
          RetryClick -> retryCount++
          is SearchHistoryEntryClick -> searchQuery.setTextAndPlaceCursorAtEnd(action.entry)
        }
      },
    )
  }

  private fun errorContent(error: Error): SearchContent = if (error is Error.Network) {
    SearchContent.NetworkError
  } else {
    SearchContent.UnknownError
  }

  private suspend fun saveSearchQuery(query: String) {
    searchHistoryRepository.addSearchQuery(query)
  }

  private fun goToAreaSearchResult(
    content: SearchContent,
    id: String,
  ) {
    val result = (content as SearchContent.ShowingResults).areaSearchResults
      .first { it.id == id }
    navigator.goToArea(
      id = id,
      name = result.name,
      path = result.pathTokens,
    )
  }

  private fun goToClimbSearchResult(
    content: SearchContent,
    id: String,
  ) {
    val result = (content as SearchContent.ShowingResults).climbSearchResults
      .first { it.id == id }
    navigator.goToClimb(
      id = id,
      name = result.name,
      path = result.path,
    )
  }
}
