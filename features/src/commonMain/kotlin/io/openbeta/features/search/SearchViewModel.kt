package io.openbeta.features.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.search.SearchHistoryRepository
import io.openbeta.data.search.SearchResults
import io.openbeta.data.search.SearchService
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.search.SearchViewState.NetworkError
import io.openbeta.features.search.SearchViewState.ShowingHistory
import io.openbeta.features.search.SearchViewState.ShowingResults
import io.openbeta.features.search.SearchViewState.UnknownError
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.permissions.PermissionsService
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val SEARCH_DEBOUNCE_MS = 200L

@OptIn(FlowPreview::class)
internal class SearchViewModel(
  private val searchService: SearchService,
  private val searchHistoryRepository: SearchHistoryRepository,
  private val navigator: Navigator,
  private val permissionsService: PermissionsService,
) : ViewModel() {

  private val currentSearchHistory: List<String>
    get() = searchHistoryRepository.searchHistory.value
      .filter { it.isNotBlank() }

  private val _viewState = MutableStateFlow<SearchViewState>(
    ShowingHistory(
      searchHistory = currentSearchHistory.toImmutableList(),
    ),
  )
  val viewState = _viewState.asStateFlow()

  private val _mapViewState = MutableStateFlow(MapViewState())
  val mapViewState = _mapViewState.asStateFlow()

  private var searchQuery = MutableStateFlow("")
  private var searchJob: Job? = null

  init {
    requestLocationPermission()
    viewModelScope.launch {
      searchQuery.debounce(SEARCH_DEBOUNCE_MS)
        .filter { it.isNotBlank() }
        .collect { search(it) }
    }

    collectSearchHistory()
  }

  private fun requestLocationPermission() = viewModelScope.launch {
    permissionsService.requestLocationPermission()
      .onSuccess { onRequestLocationPermissionSuccess() }
  }

  private fun onRequestLocationPermissionSuccess() = _mapViewState.update {
    it.copy(
      displayCurrentLocation = true,
    )
  }

  private fun collectSearchHistory() = viewModelScope.launch {
    searchHistoryRepository.searchHistory
      .collect { onSearchHistoryChange(it) }
  }

  private fun onSearchHistoryChange(searchHistory: List<String>) = _viewState.update {
    (it as? ShowingHistory)?.copy(
      searchHistory = searchHistory.toImmutableList(),
    ) ?: it
  }

  fun onSearchQueryChange(query: String) {
    searchQuery.value = query

    if (query.isBlank()) {
      cancelOngoingSearch()
      clearSearchResults()
      return
    }

    _viewState.update {
      it.copy(
        newSearchQuery = query,
      )
    }
  }

  fun onSearch(query: String) {
    search(query)
    saveSearchQuery(query)
  }

  private fun search(query: String) {
    cancelOngoingSearch()
    searchJob = viewModelScope.launch {
      searchService.search(query)
        .onSuccess(::onSearchSuccess)
        .onFailure(::onSearchFailure)
    }
  }

  private fun saveSearchQuery(query: String) = viewModelScope.launch {
    searchHistoryRepository.addSearchQuery(query)
  }

  private fun cancelOngoingSearch() = searchJob?.cancel()

  private fun clearSearchResults() = _viewState.update {
    ShowingHistory(
      searchExpanded = it.searchExpanded,
      searchQuery = "",
      searchHistory = currentSearchHistory.toImmutableList(),
    )
  }

  private fun onSearchSuccess(searchResults: SearchResults) = _viewState.update {
    ShowingResults(
      searchExpanded = it.searchExpanded,
      searchQuery = it.searchQuery,
      areaSearchResults = searchResults.areaSearchResults,
      climbSearchResults = searchResults.climbSearchResults,
    )
  }

  private fun onSearchFailure(error: Error) = _viewState.update {
    if (error is Error.Network) {
      NetworkError(
        searchExpanded = it.searchExpanded,
        searchQuery = it.searchQuery,
      )
    } else {
      UnknownError(
        searchExpanded = it.searchExpanded,
        searchQuery = it.searchQuery,
      )
    }
  }

  fun onSearchExpandedChange(expanded: Boolean) {
    _viewState.update {
      it.copy(
        newSearchQuery = "",
        newSearchExpanded = expanded,
      )
    }
    searchQuery.value = ""
  }

  fun onBackClick() {
    _viewState.update {
      ShowingHistory(
        searchExpanded = false,
        searchQuery = "",
        searchHistory = currentSearchHistory.toImmutableList(),
      )
    }
    searchQuery.value = ""
  }

  fun onClearClick() {
    clearSearchResults()
    searchQuery.value = ""
  }

  fun onAreaFilterClick() = _viewState.update {
    (it as ShowingResults).copy(
      areaFilterSelected = !it.areaFilterSelected,
    )
  }

  fun onClimbFilterClick() = _viewState.update {
    (it as ShowingResults).copy(
      climbFilterSelected = !it.climbFilterSelected,
    )
  }

  fun onAreaSearchResultClick(id: String) {
    saveSearchQuery(viewState.value.searchQuery)

    val result = (viewState.value as ShowingResults).areaSearchResults
      .first { it.id == id }
    navigator.navigate(
      AreaScreen(
        id = id,
        name = result.name,
        path = result.pathTokens,
      ),
    )
  }

  fun onClimbSearchResultClick(id: String) {
    saveSearchQuery(viewState.value.searchQuery)

    val result = (viewState.value as ShowingResults).climbSearchResults
      .first { it.id == id }
    navigator.navigate(
      ClimbScreen(
        id = id,
        name = result.name,
        path = result.path,
      ),
    )
  }

  fun onSearchHistoryEntryClick(entry: String) {
    _viewState.update {
      SearchViewState.Loading(
        searchExpanded = it.searchExpanded,
        searchQuery = entry,
      )
    }
    searchQuery.value = entry
  }

  fun onRetryClick() {
    _viewState.update {
      SearchViewState.Loading(
        searchExpanded = it.searchExpanded,
        searchQuery = it.searchQuery,
      )
    }
    search(query = viewState.value.searchQuery)
  }
}
