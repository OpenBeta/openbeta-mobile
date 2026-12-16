package io.openbeta.features.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.location.Location
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.features.home.HomeUiAction.BottomSheetAreaClick
import io.openbeta.features.home.HomeUiAction.CompassClick
import io.openbeta.features.home.HomeUiAction.SatelliteButtonClick
import io.openbeta.features.home.HomeUiAction.UserLocationClick
import io.openbeta.features.map.MapController
import io.openbeta.features.navdrawer.NavDrawerUiModel
import io.openbeta.features.search.SearchUiModel
import io.openbeta.location.DeviceLocation
import io.openbeta.location.LocationService
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.permissions.PermissionsService
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.getString

@Suppress("detekt:LongParameterList")
internal class HomeUiModel(
  private val navigator: HomeNavigator,
  private val mapSettingsRepository: MapSettingsRepository,
  private val snackbarManager: SnackbarManager,
  private val permissionsService: PermissionsService,
  private val mapController: MapController,
  private val locationService: LocationService,
  private val searchUiModel: SearchUiModel,
  private val navDrawerUiModel: NavDrawerUiModel,
) : UiModel<HomeUiState> {

  @Composable
  override fun produceState(): HomeUiState {
    val scope = retainCoroutineScope()
    val satelliteEnabled by mapSettingsRepository.satelliteEnabled.collectAsStateWithLifecycle()
    var displayCurrentLocation by retain { mutableStateOf(false) }
    var locationPermissionRequested by retain { mutableStateOf(false) }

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

    return HomeUiState(
      search = searchUiModel.produceState(),
      satelliteEnabled = satelliteEnabled,
      displayCurrentLocation = displayCurrentLocation,
      navDrawer = navDrawerUiModel.produceState(),
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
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

  private suspend fun saveSatelliteEnabled(enabled: Boolean): Boolean =
    mapSettingsRepository.setSatelliteEnabled(enabled).isOk

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }
}

private fun DeviceLocation.toLocation() = Location(
  latitude = latitude,
  longitude = longitude,
)
