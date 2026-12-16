package io.openbeta.features.home

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.michaelbull.result.fold
import io.openbeta.data.location.Location
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.search.SearchHistoryRepository
import io.openbeta.data.search.SearchService
import io.openbeta.features.home.HomeUiAction.AreaFilterClick
import io.openbeta.features.home.HomeUiAction.AreaSearchResultClick
import io.openbeta.features.home.HomeUiAction.BackClick
import io.openbeta.features.home.HomeUiAction.BottomSheetAreaClick
import io.openbeta.features.home.HomeUiAction.ClearClick
import io.openbeta.features.home.HomeUiAction.ClimbFilterClick
import io.openbeta.features.home.HomeUiAction.ClimbSearchResultClick
import io.openbeta.features.home.HomeUiAction.CompassClick
import io.openbeta.features.home.HomeUiAction.RetryClick
import io.openbeta.features.home.HomeUiAction.SatelliteButtonClick
import io.openbeta.features.home.HomeUiAction.Search
import io.openbeta.features.home.HomeUiAction.SearchHistoryEntryClick
import io.openbeta.features.home.HomeUiAction.UserLocationClick
import io.openbeta.features.map.MapController
import io.openbeta.features.navdrawer.NavDrawerUiModel
import io.openbeta.location.DeviceLocation
import io.openbeta.location.LocationService
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.permissions.PermissionsService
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
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.getString
import kotlin.time.Duration.Companion.milliseconds

private val SEARCH_DEBOUNCE = 200.milliseconds

@Suppress("detekt:LongParameterList")
internal class HomeUiModel(
  private val navigator: HomeNavigator,
  private val searchService: SearchService,
  private val searchHistoryRepository: SearchHistoryRepository,
  private val mapSettingsRepository: MapSettingsRepository,
  private val snackbarManager: SnackbarManager,
  private val permissionsService: PermissionsService,
  private val mapController: MapController,
  private val locationService: LocationService,
  private val navDrawerUiModel: NavDrawerUiModel,
) : UiModel<HomeUiState> {

  @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
  @Suppress("detekt:CyclomaticComplexMethod", "detekt:LongMethod")
  @Composable
  override fun produceState(): HomeUiState {
    val scope = retainCoroutineScope()
    val searchQuery = retain { TextFieldState() }
    val searchHistory by searchHistoryRepository.searchHistory.collectAsStateWithLifecycle()
    val satelliteEnabled by mapSettingsRepository.satelliteEnabled.collectAsStateWithLifecycle()
    var displayCurrentLocation by retain { mutableStateOf(false) }
    var locationPermissionRequested by retain { mutableStateOf(false) }
    var retryCount by retain { mutableIntStateOf(0) }
    var areaFilterSelected by retain { mutableStateOf(true) }
    var climbFilterSelected by retain { mutableStateOf(true) }
    val search by collectAsRetainedStateWithLifecycle(
      retryCount,
      initialValue = null,
    ) {
      snapshotFlow { searchQuery.text.toString() }
        .debounce(SEARCH_DEBOUNCE)
        .mapLatest { query -> if (query.isBlank()) null else query to searchService.search(query) }
    }

    LaunchedEffect(Unit) {
      if (locationPermissionRequested) return@LaunchedEffect
      locationPermissionRequested = true

      scope.launch {
        if (requestLocationPermission()) {
          displayCurrentLocation = true
          locationService.startLocationTracking()
          centerMapOnDeviceLocation()
        }
      }
    }

    val query = searchQuery.text.toString()
    val content = search?.second?.takeIf { query.isNotBlank() }?.fold(
      success = { results ->
        HomeContent.ShowingResults(
          areaSearchResults = results.areaSearchResults,
          climbSearchResults = results.climbSearchResults,
          areaFilterSelected = areaFilterSelected,
          climbFilterSelected = climbFilterSelected,
        )
      },
      failure = { error -> if (error is Error.Network) HomeContent.NetworkError else HomeContent.UnknownError },
    ) ?: HomeContent.ShowingHistory(searchHistory = searchHistory.filter { it.isNotBlank() })

    return HomeUiState(
      searchQuery = searchQuery,
      loading = query.isNotBlank() && search?.first != query,
      content = content,
      satelliteEnabled = satelliteEnabled,
      displayCurrentLocation = displayCurrentLocation,
      navDrawer = navDrawerUiModel.produceState(),
      onAction = { action ->
        log.i { "Ui Action: $action" }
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

          BackClick, ClearClick -> {
            searchQuery.clearText()
            areaFilterSelected = true
            climbFilterSelected = true
          }

          is Search -> scope.launch { saveSearchQuery(action.query) }
          RetryClick -> retryCount++
          is SearchHistoryEntryClick -> searchQuery.setTextAndPlaceCursorAtEnd(action.entry)
          is BottomSheetAreaClick -> navigator.goToArea(
            id = action.area.id,
            name = action.area.name,
            path = action.area.path,
          )

          SatelliteButtonClick -> scope.launch {
            if (!saveSatelliteEnabled(!satelliteEnabled)) showErrorSnackbar()
          }

          CompassClick -> scope.launch { mapController.resetBearing() }
          UserLocationClick -> scope.launch { centerMapOnDeviceLocation() }
        }
      },
    )
  }

  private suspend fun requestLocationPermission(): Boolean {
    if (permissionsService.isLocationPermissionGranted()) {
      return !locationService.isLocationTrackingActive()
    }

    return permissionsService.requestLocationPermission().isOk
  }

  private suspend fun centerMapOnDeviceLocation() {
    val lastKnownLocation = locationService.getLastKnownLocation()?.toLocation() ?: return
    mapController.centerOnLocation(lastKnownLocation)
  }

  private suspend fun saveSearchQuery(query: String) {
    searchHistoryRepository.addSearchQuery(query)
  }

  private suspend fun saveSatelliteEnabled(enabled: Boolean): Boolean =
    mapSettingsRepository.setSatelliteEnabled(enabled).isOk

  private fun goToAreaSearchResult(
    content: HomeContent,
    id: String,
  ) {
    val result = (content as HomeContent.ShowingResults).areaSearchResults
      .first { it.id == id }
    navigator.goToArea(
      id = id,
      name = result.name,
      path = result.pathTokens,
    )
  }

  private fun goToClimbSearchResult(
    content: HomeContent,
    id: String,
  ) {
    val result = (content as HomeContent.ShowingResults).climbSearchResults
      .first { it.id == id }
    navigator.goToClimb(
      id = id,
      name = result.name,
      path = result.path,
    )
  }

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }
}

private fun DeviceLocation.toLocation() = Location(
  latitude = latitude,
  longitude = longitude,
)
