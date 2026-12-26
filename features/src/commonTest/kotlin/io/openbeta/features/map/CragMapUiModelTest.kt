package io.openbeta.features.map

import app.cash.turbine.test
import io.openbeta.data.location.Location
import io.openbeta.data.map.CragMapArea
import io.openbeta.data.settings.LengthUnit
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.map.CragMapUiAction.BottomSheetAreaClick
import io.openbeta.features.map.CragMapUiAction.CompassClick
import io.openbeta.features.map.CragMapUiAction.SatelliteButtonClick
import io.openbeta.features.map.CragMapUiAction.UserLocationClick
import io.openbeta.features.testfixtures.FakeLocationService
import io.openbeta.features.testfixtures.FakeMapSettingsRepository
import io.openbeta.features.testfixtures.FakePermissionsService
import io.openbeta.features.testfixtures.FakeSettingsRepository
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.location.DeviceLocation
import io.openbeta.notification.snackbar.SnackbarEvent
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class CragMapUiModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val mapSettingsRepository = FakeMapSettingsRepository()
  private val settingsRepository = FakeSettingsRepository()
  private val snackbarManager = SnackbarManager()
  private val permissionsService = FakePermissionsService()
  private val mapController = MapController()
  private val locationService = FakeLocationService(
    DeviceLocation(
      longitude = -105.0,
      latitude = 40.0,
      accuracy = 1.0,
    ),
  )
  private val areaNavKeys = mutableListOf<AreaNavKey>()
  private val uiModel = CragMapUiModel(
    navigator = CragMapNavigator(onGoToArea = { areaNavKeys += it }),
    mapSettingsRepository = mapSettingsRepository,
    settingsRepository = settingsRepository,
    snackbarManager = snackbarManager,
    permissionsService = permissionsService,
    mapController = mapController,
    locationService = locationService,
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
  fun grantedPermissionStartsTrackingAndCentersMap() = runTest(testDispatcher) {
    permissionsService.locationPermissionGranted = true

    uiModel.uiStates().test {
      awaitState { it.displayCurrentLocation }

      assertTrue(locationService.trackingActive)
      assertEquals(0, permissionsService.requestCount)
      assertMapCentersOnDeviceLocation()
    }
  }

  @Test
  fun acceptedPermissionRequestStartsTracking() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitState { it.displayCurrentLocation }

      assertTrue(locationService.trackingActive)
      assertEquals(1, permissionsService.requestCount)
    }
  }

  @Test
  fun rejectedPermissionRequestDoesNotStartTracking() = runTest(testDispatcher) {
    permissionsService.requestError = Error.SystemPermissionDeniedError

    uiModel.uiStates().test {
      assertFalse(awaitItem().displayCurrentLocation)

      assertFalse(locationService.trackingActive)
      assertEquals(1, permissionsService.requestCount)
      expectNoEvents()
    }
  }

  @Test
  fun deniedPermissionIsNotRequestedAgain() = runTest(testDispatcher) {
    permissionsService.locationPermissionDenied = true

    uiModel.uiStates().test {
      assertFalse(awaitItem().displayCurrentLocation)

      assertFalse(locationService.trackingActive)
      assertEquals(0, permissionsService.requestCount)
      expectNoEvents()
    }
  }

  @Test
  fun mapIsNotCenteredWhenTrackingIsAlreadyActive() = runTest(testDispatcher) {
    permissionsService.locationPermissionGranted = true
    locationService.trackingActive = true

    uiModel.uiStates().test {
      awaitState { it.displayCurrentLocation }

      mapController.mapEvents.test { expectNoEvents() }
    }
  }

  @Test
  fun satelliteButtonClickTogglesSatellite() = runTest(testDispatcher) {
    permissionsService.locationPermissionDenied = true

    uiModel.uiStates().test {
      awaitItem().onAction(SatelliteButtonClick)
      val satelliteState = awaitItem()
      assertTrue(satelliteState.satelliteEnabled)

      satelliteState.onAction(SatelliteButtonClick)
      assertFalse(awaitItem().satelliteEnabled)
    }
  }

  @Test
  fun satelliteSaveErrorShowsSnackbar() = runTest(testDispatcher) {
    permissionsService.locationPermissionDenied = true
    mapSettingsRepository.writeError = Error.DbError.WriteError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(SatelliteButtonClick)

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
      expectNoEvents()
    }
  }

  @Test
  fun lengthUnitFollowsSettings() = runTest(testDispatcher) {
    permissionsService.locationPermissionDenied = true

    uiModel.uiStates().test {
      assertEquals(LengthUnit.Meters, awaitItem().lengthUnit)

      settingsRepository.lengthUnit.value = LengthUnit.Feet

      assertEquals(LengthUnit.Feet, awaitItem().lengthUnit)
    }
  }

  @Test
  fun compassClickResetsBearing() = runTest(testDispatcher) {
    permissionsService.locationPermissionDenied = true

    uiModel.uiStates().test {
      awaitItem().onAction(CompassClick)

      assertEquals(MapEvent.ResetBearing, mapController.mapEvents.first())
    }
  }

  @Test
  fun userLocationClickCentersMap() = runTest(testDispatcher) {
    permissionsService.locationPermissionDenied = true

    uiModel.uiStates().test {
      awaitItem().onAction(UserLocationClick)

      assertMapCentersOnDeviceLocation()
    }
  }

  @Test
  fun bottomSheetAreaClickGoesToArea() = runTest(testDispatcher) {
    permissionsService.locationPermissionDenied = true

    uiModel.uiStates().test {
      awaitItem().onAction(
        BottomSheetAreaClick(
          CragMapArea(
            id = "area",
            name = "Area",
            path = listOf("USA", "Area"),
            description = "",
            climbs = emptyList(),
          ),
        ),
      )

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
    }
  }

  private suspend fun assertMapCentersOnDeviceLocation() {
    val event = assertIs<MapEvent.CenterOnLocation>(mapController.mapEvents.first())
    assertEquals(
      Location(
        latitude = 40.0,
        longitude = -105.0,
      ),
      event.location,
    )
  }
}
