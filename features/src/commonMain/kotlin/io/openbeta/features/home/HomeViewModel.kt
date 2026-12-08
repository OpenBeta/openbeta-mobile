package io.openbeta.features.home

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.location.Location
import io.openbeta.data.map.CragMapArea
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.search.SearchHistoryRepository
import io.openbeta.data.search.SearchResults
import io.openbeta.data.search.SearchService
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.features.about.AboutScreen
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.bookmarks.BookmarksScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.home.HomeUiAction.AreaFilterClick
import io.openbeta.features.home.HomeUiAction.AreaSearchResultClick
import io.openbeta.features.home.HomeUiAction.BackClick
import io.openbeta.features.home.HomeUiAction.BottomSheetAreaClick
import io.openbeta.features.home.HomeUiAction.ClearClick
import io.openbeta.features.home.HomeUiAction.ClimbFilterClick
import io.openbeta.features.home.HomeUiAction.ClimbSearchResultClick
import io.openbeta.features.home.HomeUiAction.CompassClick
import io.openbeta.features.home.HomeUiAction.MenuClick
import io.openbeta.features.home.HomeUiAction.RetryClick
import io.openbeta.features.home.HomeUiAction.SatelliteButtonClick
import io.openbeta.features.home.HomeUiAction.Search
import io.openbeta.features.home.HomeUiAction.SearchHistoryEntryClick
import io.openbeta.features.home.HomeUiAction.UserLocationClick
import io.openbeta.features.home.HomeViewState.NetworkError
import io.openbeta.features.home.HomeViewState.ShowingHistory
import io.openbeta.features.home.HomeViewState.ShowingResults
import io.openbeta.features.home.HomeViewState.UnknownError
import io.openbeta.features.home.NavDrawerEvent.Open
import io.openbeta.features.logbook.LogbookScreen
import io.openbeta.features.map.MapController
import io.openbeta.features.navdrawer.NavDrawerUiAction
import io.openbeta.features.navdrawer.NavDrawerViewState
import io.openbeta.features.profile.ProfileScreen
import io.openbeta.features.settings.SettingsScreen
import io.openbeta.features.signin.SignInScreen
import io.openbeta.location.DeviceLocation
import io.openbeta.location.LocationService
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.appstore.AppStoreLauncher
import io.openbeta.ui.common.email.EmailLauncher
import io.openbeta.ui.common.permissions.PermissionsService
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import io.openbeta.util.common.version.VersionProvider
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_feedback_email
import openbeta.features.generated.resources.common_feedback_email_subject
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_urls_open_beta_forums
import org.jetbrains.compose.resources.getString
import kotlin.time.Duration.Companion.milliseconds

private val SEARCH_DEBOUNCE = 200.milliseconds

@Suppress("detekt:LongParameterList")
internal class HomeViewModel(
  private val searchService: SearchService,
  private val searchHistoryRepository: SearchHistoryRepository,
  private val mapSettingsRepository: MapSettingsRepository,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
  private val permissionsService: PermissionsService,
  private val userRepository: UserRepository,
  private val webLauncher: WebLauncher,
  private val mapController: MapController,
  private val appStoreLauncher: AppStoreLauncher,
  private val emailLauncher: EmailLauncher,
  private val locationService: LocationService,
  versionProvider: VersionProvider,
) : ViewModel() {

  private val currentUser: User?
    get() = userRepository.currentlyLoggedInUser.value

  private val currentSearchHistory: List<String>
    get() = searchHistoryRepository.searchHistory.value
      .filter { it.isNotBlank() }

  val searchQuery = TextFieldState()

  private val _loading = MutableStateFlow(false)
  val loading = _loading.asStateFlow()

  private val _viewState = MutableStateFlow<HomeViewState>(
    ShowingHistory(
      searchHistory = currentSearchHistory.toImmutableList(),
    ),
  )
  val viewState = _viewState.asStateFlow()

  private val _mapViewState = MutableStateFlow(
    MapViewState(
      satelliteEnabled = mapSettingsRepository.satelliteEnabled.value,
    ),
  )
  val mapViewState = _mapViewState.asStateFlow()

  private val _navDrawerViewState = MutableStateFlow(
    NavDrawerViewState(
      user = userRepository.currentlyLoggedInUser.value,
      version = versionProvider.version,
    ),
  )
  val navDrawerViewState = _navDrawerViewState.asStateFlow()

  private val _navDrawerEvents = MutableSharedFlow<NavDrawerEvent>()
  val navDrawerEvents = _navDrawerEvents.asSharedFlow()

  private var searchJob: Job? = null

  init {
    requestLocationPermission()

    observeSearchQuery()
    observeCurrentUser()
    collectSearchHistory()
  }

  @Suppress("detekt:CyclomaticComplexMethod")
  fun onHomeUiAction(action: HomeUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      AreaFilterClick -> onAreaFilterClick()
      is AreaSearchResultClick -> onAreaSearchResultClick(action.id)
      BackClick -> onBackClick()
      is BottomSheetAreaClick -> onBottomSheetAreaClick(action.area)
      ClearClick -> onClearClick()
      ClimbFilterClick -> onClimbFilterClick()
      is ClimbSearchResultClick -> onClimbSearchResultClick(action.id)
      CompassClick -> onCompassClick()
      MenuClick -> onMenuClick()
      RetryClick -> onRetryClick()
      SatelliteButtonClick -> onSatelliteButtonClick()
      is Search -> onSearch(action.query)
      is SearchHistoryEntryClick -> onSearchHistoryEntryClick(action.entry)
      UserLocationClick -> onUserLocationClick()
    }
  }

  fun onNavDrawerUiAction(action: NavDrawerUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      NavDrawerUiAction.AboutClick -> onAboutClicked()
      NavDrawerUiAction.BookmarksClick -> onBookmarksClick()
      NavDrawerUiAction.FeedbackClick -> onFeedbackClick()
      NavDrawerUiAction.ForumsClick -> onForumsClick()
      NavDrawerUiAction.LogBookClick -> onLogBookClick()
      NavDrawerUiAction.ProfileClick -> onProfileClick()
      NavDrawerUiAction.RateAppClick -> onRateAppClick()
      NavDrawerUiAction.SettingsClick -> onSettingsClicked()
      NavDrawerUiAction.SignInClick -> onSignInClicked()
    }
  }

  @OptIn(FlowPreview::class)
  private fun observeSearchQuery() = snapshotFlow { searchQuery.text }
    .debounce(SEARCH_DEBOUNCE)
    .map { it.toString() }
    .onEach(::onSearchQueryChange)
    .launchIn(viewModelScope)

  private fun onSearchQueryChange(query: String) {
    if (query.isBlank()) {
      _loading.value = false
      cancelOngoingSearch()
      clearSearchResults()
    } else {
      search(query)
    }
  }

  private fun requestLocationPermission() = viewModelScope.launch {
    if (permissionsService.isLocationPermissionGranted()) {
      if (!locationService.isLocationTrackingActive()) {
        onRequestLocationPermissionSuccess()
      }
      return@launch
    }

    permissionsService.requestLocationPermission()
      .onSuccess { onRequestLocationPermissionSuccess() }
  }

  private fun onRequestLocationPermissionSuccess() {
    _mapViewState.update { state ->
      state.copy(displayCurrentLocation = true)
    }
    viewModelScope.launch {
      locationService.startLocationTracking()
      centerMapOnDeviceLocation()
    }
  }

  private fun collectSearchHistory() = viewModelScope.launch {
    searchHistoryRepository.searchHistory
      .collect { onSearchHistoryChange(it) }
  }

  private fun onSearchHistoryChange(searchHistory: List<String>) = _viewState.update { state ->
    (state as? ShowingHistory)?.copy(
      searchHistory = searchHistory.toImmutableList(),
    ) ?: state
  }

  private fun observeCurrentUser() = userRepository.currentlyLoggedInUser
    .onEach { onUserChange(it) }
    .launchIn(viewModelScope)

  private fun onUserChange(user: User?) = _navDrawerViewState.update {
    it.copy(user = user)
  }

  private fun onSearch(query: String) {
    search(query)
    saveSearchQuery()
  }

  private fun search(query: String) {
    cancelOngoingSearch()
    _loading.value = true
    searchJob = viewModelScope.launch {
      searchService.search(query)
        .onSuccess(::onSearchSuccess)
        .onFailure(::onSearchFailure)
    }
  }

  private fun saveSearchQuery() = viewModelScope.launch {
    searchHistoryRepository.addSearchQuery(searchQuery.text.toString())
  }

  private fun cancelOngoingSearch() = searchJob?.cancel()

  private fun clearSearchResults() = _viewState.update {
    ShowingHistory(searchHistory = currentSearchHistory.toImmutableList())
  }

  private fun onSearchSuccess(searchResults: SearchResults) {
    _loading.value = false
    _viewState.update { state ->
      ShowingResults(
        areaSearchResults = searchResults.areaSearchResults,
        climbSearchResults = searchResults.climbSearchResults,
        areaFilterSelected = (state as? ShowingResults)?.areaFilterSelected != false,
        climbFilterSelected = (state as? ShowingResults)?.climbFilterSelected != false,
      )
    }
  }

  private fun onSearchFailure(error: Error) {
    _loading.value = false
    _viewState.update {
      if (error is Error.Network) {
        NetworkError
      } else {
        UnknownError
      }
    }
  }

  private fun onMenuClick() {
    openNavDrawer()
  }

  private fun onBackClick() {
    searchQuery.clearText()
    _loading.value = false
    _viewState.update {
      ShowingHistory(searchHistory = currentSearchHistory.toImmutableList())
    }
  }

  private fun onClearClick() {
    searchQuery.clearText()
    clearSearchResults()
  }

  private fun onAreaFilterClick() = _viewState.update { state ->
    (state as ShowingResults).copy(
      areaFilterSelected = !state.areaFilterSelected,
    )
  }

  private fun onClimbFilterClick() = _viewState.update { state ->
    (state as ShowingResults).copy(
      climbFilterSelected = !state.climbFilterSelected,
    )
  }

  private fun onAreaSearchResultClick(id: String) {
    saveSearchQuery()

    val result = (viewState.value as ShowingResults).areaSearchResults
      .first { it.id == id }
    val areaScreen = AreaScreen(
      id = id,
      name = result.name,
      path = result.pathTokens,
    )
    viewModelScope.launch { navigator.navigate(areaScreen) }
  }

  private fun onClimbSearchResultClick(id: String) {
    saveSearchQuery()

    val result = (viewState.value as ShowingResults).climbSearchResults
      .first { it.id == id }
    val climbScreen = ClimbScreen(
      id = id,
      name = result.name,
      path = result.path,
    )
    viewModelScope.launch { navigator.navigate(climbScreen) }
  }

  private fun onSearchHistoryEntryClick(entry: String) {
    searchQuery.setTextAndPlaceCursorAtEnd(entry)
  }

  private fun onRetryClick() {
    search(query = searchQuery.text.toString())
  }

  private fun onBottomSheetAreaClick(area: CragMapArea) {
    val areaScreen = AreaScreen(
      id = area.id,
      name = area.name,
      path = area.path,
    )
    viewModelScope.launch { navigator.navigate(areaScreen) }
  }

  private fun onSatelliteButtonClick() {
    _mapViewState.update {
      it.copy(satelliteEnabled = !it.satelliteEnabled)
    }
    viewModelScope.launch {
      mapSettingsRepository.setSatelliteEnabled(mapViewState.value.satelliteEnabled)
        .onFailure { onSetSatelliteEnabledFailure() }
    }
  }

  private fun onSetSatelliteEnabledFailure() {
    _mapViewState.update {
      it.copy(satelliteEnabled = !it.satelliteEnabled)
    }
    viewModelScope.launch {
      snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
    }
  }

  private fun onCompassClick() {
    viewModelScope.launch { mapController.resetBearing() }
  }

  private fun onUserLocationClick() {
    viewModelScope.launch { centerMapOnDeviceLocation() }
  }

  private suspend fun centerMapOnDeviceLocation() {
    val lastKnownLocation = locationService.getLastKnownLocation()?.toLocation() ?: return
    mapController.centerOnLocation(lastKnownLocation)
  }

  private fun onLogBookClick() {
    val user = currentUser
    val userId = checkNotNull(user?.id)
    val logbookScreen = LogbookScreen(userId = userId)
    viewModelScope.launch { navigator.navigate(logbookScreen) }
  }

  private fun onBookmarksClick() {
    viewModelScope.launch { navigator.navigate(BookmarksScreen()) }
  }

  private fun onForumsClick() {
    viewModelScope.launch {
      val forumsUrl = getString(Res.string.common_urls_open_beta_forums)
      webLauncher.openUrl(forumsUrl)
        .onFailure { showErrorSnackbar() }
    }
  }

  private fun onSettingsClicked() {
    viewModelScope.launch { navigator.navigate(SettingsScreen()) }
  }

  private fun onSignInClicked() {
    viewModelScope.launch { navigator.navigate(SignInScreen()) }
  }

  private fun onAboutClicked() {
    viewModelScope.launch { navigator.navigate(AboutScreen()) }
  }

  private fun onProfileClick() {
    viewModelScope.launch {
      val profileScreen = ProfileScreen(userId = checkNotNull(currentUser).id)
      navigator.navigate(profileScreen)
    }
  }

  private fun onRateAppClick() {
    viewModelScope.launch {
      appStoreLauncher.launchAppStore()
    }
  }

  private fun onFeedbackClick() {
    viewModelScope.launch {
      emailLauncher.launchEmailClient(
        recipient = getString(Res.string.common_feedback_email),
        subject = getString(Res.string.common_feedback_email_subject),
      ).onFailure { showErrorSnackbar() }
    }
  }

  private fun showErrorSnackbar() = viewModelScope.launch {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }

  private fun openNavDrawer() = viewModelScope.launch {
    _navDrawerEvents.emit(Open)
  }
}

internal enum class NavDrawerEvent {
  Open,
  Close,
}

private fun DeviceLocation.toLocation() = Location(
  latitude = latitude,
  longitude = longitude,
)
