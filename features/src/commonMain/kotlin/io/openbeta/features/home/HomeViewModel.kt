package io.openbeta.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.map.CragMapAreaParser
import io.openbeta.data.search.SearchHistoryRepository
import io.openbeta.data.search.SearchResults
import io.openbeta.data.search.SearchService
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.bookmarks.BookmarksScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.home.BottomSheetEvent.Hide
import io.openbeta.features.home.BottomSheetEvent.Show
import io.openbeta.features.home.NavDrawerEvent.Close
import io.openbeta.features.home.NavDrawerEvent.Open
import io.openbeta.features.home.HomeViewState.NetworkError
import io.openbeta.features.home.HomeViewState.ShowingHistory
import io.openbeta.features.home.HomeViewState.ShowingResults
import io.openbeta.features.home.HomeViewState.UnknownError
import io.openbeta.features.navdrawer.NavDrawerViewState
import io.openbeta.features.profile.ProfileScreen
import io.openbeta.features.settings.SettingsScreen
import io.openbeta.features.signin.SignInScreen
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.permissions.PermissionsService
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val SEARCH_DEBOUNCE_MS = 200L

@OptIn(FlowPreview::class)
internal class HomeViewModel(
  private val searchService: SearchService,
  private val searchHistoryRepository: SearchHistoryRepository,
  private val navigator: Navigator,
  private val permissionsService: PermissionsService,
  private val cragMapAreaParser: CragMapAreaParser,
  private val userRepository: UserRepository,
) : ViewModel(), HomeActionHandler {

  private val currentUser: User?
    get() = userRepository.currentlyLoggedInUser.value

  private val currentSearchHistory: List<String>
    get() = searchHistoryRepository.searchHistory.value
      .filter { it.isNotBlank() }

  private val _viewState = MutableStateFlow<HomeViewState>(
    ShowingHistory(
      searchHistory = currentSearchHistory.toImmutableList(),
    ),
  )
  val viewState = _viewState.asStateFlow()

  private val _mapViewState = MutableStateFlow(MapViewState())
  val mapViewState = _mapViewState.asStateFlow()

  private val _navDrawerViewState = MutableStateFlow(
    NavDrawerViewState(user = userRepository.currentlyLoggedInUser.value),
  )
  val navDrawerViewState = _navDrawerViewState.asStateFlow()

  private val _bottomSheetEvents = MutableSharedFlow<BottomSheetEvent>()
  val bottomSheetEvents = _bottomSheetEvents.asSharedFlow()

  private val _navDrawerEvents = MutableSharedFlow<NavDrawerEvent>()
  val navDrawerEvents = _navDrawerEvents.asSharedFlow()

  private var searchQuery = MutableStateFlow("")
  private var searchJob: Job? = null

  init {
    requestLocationPermission()
    viewModelScope.launch {
      searchQuery.debounce(SEARCH_DEBOUNCE_MS)
        .filter { it.isNotBlank() }
        .collect { search(it) }
    }

    observeCurrentUser()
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

  private fun observeCurrentUser() = userRepository.currentlyLoggedInUser
    .onEach { onUserChange(it) }
    .launchIn(viewModelScope)

  private fun onUserChange(user: User?) = _navDrawerViewState.update {
    it.copy(user = user)
  }

  override fun onSearchQueryChange(query: String) {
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

  override fun onSearch(query: String) {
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

  override fun onSearchExpandedChange(expanded: Boolean) {
    _viewState.update {
      it.copy(
        newSearchQuery = "",
        newSearchExpanded = expanded,
      )
    }
    if (expanded) {
      hideBottomSheet()
    }
    searchQuery.value = ""
  }

  override fun onMenuClick() {
    openNavDrawer()
  }

  override fun onBackClick() {
    _viewState.update {
      ShowingHistory(
        searchExpanded = false,
        searchQuery = "",
        searchHistory = currentSearchHistory.toImmutableList(),
      )
    }
    searchQuery.value = ""
  }

  override fun onClearClick() {
    clearSearchResults()
    searchQuery.value = ""
  }

  override fun onAreaFilterClick() = _viewState.update {
    (it as ShowingResults).copy(
      areaFilterSelected = !it.areaFilterSelected,
    )
  }

  override fun onClimbFilterClick() = _viewState.update {
    (it as ShowingResults).copy(
      climbFilterSelected = !it.climbFilterSelected,
    )
  }

  override fun onAreaSearchResultClick(id: String) {
    saveSearchQuery(viewState.value.searchQuery)

    val result = (viewState.value as ShowingResults).areaSearchResults
      .first { it.id == id }
    val areaScreen = AreaScreen(
      id = id,
      name = result.name,
      path = result.pathTokens,
    )
    viewModelScope.launch { navigator.navigate(areaScreen) }
  }

  override fun onClimbSearchResultClick(id: String) {
    saveSearchQuery(viewState.value.searchQuery)

    val result = (viewState.value as ShowingResults).climbSearchResults
      .first { it.id == id }
    val climbScreen = ClimbScreen(
      id = id,
      name = result.name,
      path = result.path,
    )
    viewModelScope.launch { navigator.navigate(climbScreen) }
  }

  override fun onSearchHistoryEntryClick(entry: String) {
    _viewState.update {
      HomeViewState.Loading(
        searchExpanded = it.searchExpanded,
        searchQuery = entry,
      )
    }
    searchQuery.value = entry
  }

  override fun onRetryClick() {
    _viewState.update {
      HomeViewState.Loading(
        searchExpanded = it.searchExpanded,
        searchQuery = it.searchQuery,
      )
    }
    search(query = viewState.value.searchQuery)
  }

  override fun onCragMapAreaClicked(jsonString: String) {
    val cragMapArea = cragMapAreaParser.parseCragMapArea(jsonString)
    _mapViewState.update {
      it.copy(
        selectedArea = cragMapArea,
      )
    }
    showBottomSheet()
  }

  override fun onBottomSheetAreaClicked(id: String) {
    val selectedArea = checkNotNull(mapViewState.value.selectedArea)
    val areaScreen = AreaScreen(
      id = id,
      name = selectedArea.name,
      path = selectedArea.path,
    )
    viewModelScope.launch { navigator.navigate(areaScreen) }
  }

  override fun onBookmarksClick() {
    viewModelScope.launch { navigator.navigate(BookmarksScreen()) }
  }

  override fun onSettingsClicked() {
    viewModelScope.launch { navigator.navigate(SettingsScreen()) }
  }

  override fun onSignInClicked() {
    viewModelScope.launch { navigator.navigate(SignInScreen()) }
  }

  override fun onProfileClick() {
    viewModelScope.launch {
      val profileScreen = ProfileScreen(userId = checkNotNull(currentUser).id)
      navigator.navigate(profileScreen)
    }
  }

  private fun showBottomSheet() = viewModelScope.launch {
    _bottomSheetEvents.emit(Show)
  }

  private fun hideBottomSheet() = viewModelScope.launch {
    _bottomSheetEvents.emit(Hide)
  }

  private fun openNavDrawer() = viewModelScope.launch {
    _navDrawerEvents.emit(Open)
  }

  @Suppress("detekt:UnusedPrivateMember")
  private fun closeNavDrawer() = viewModelScope.launch {
    _navDrawerEvents.emit(Close)
  }
}

internal enum class BottomSheetEvent {
  Show,
  Hide,
}

internal enum class NavDrawerEvent {
  Open,
  Close,
}
