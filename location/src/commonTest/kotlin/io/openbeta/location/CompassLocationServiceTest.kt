package io.openbeta.location

import app.cash.turbine.test
import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import dev.jordond.compass.Coordinates
import dev.jordond.compass.Location
import dev.jordond.compass.Priority
import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.LocationRequest
import dev.jordond.compass.geolocation.Locator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CompassLocationServiceTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val locator = FakeLocator()
  private val locationService = CompassLocationService(
    geolocator = Geolocator(
      locator = locator,
      dispatcher = testDispatcher,
    ),
    coroutineContext = testDispatcher,
  )

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun getLastKnownLocationReturnsCurrentLocation() = runTest(testDispatcher) {
    locator.currentLocation = location(
      latitude = 40.0,
      longitude = -105.0,
      accuracy = 5.0,
    )

    assertEquals(
      DeviceLocation(
        longitude = -105.0,
        latitude = 40.0,
        accuracy = 5.0,
      ),
      locationService.getLastKnownLocation(),
    )
  }

  @Test
  fun getLastKnownLocationWithoutLocationReturnsNull() = runTest(testDispatcher) {
    assertNull(locationService.getLastKnownLocation())
  }

  @Test
  fun trackingIsInactiveUntilStarted() = runTest(testDispatcher) {
    assertFalse(locationService.isLocationTrackingActive())
  }

  @Test
  fun startLocationTrackingRequestsAccurateUpdates() = runTest(testDispatcher) {
    locationService.startLocationTracking()

    assertTrue(locationService.isLocationTrackingActive())
    val request = locator.trackRequests.single()
    assertEquals(Priority.HighAccuracy, request.priority)
    assertEquals(10_000L, request.interval)
    assertTrue(request.ignoreAvailableCheck)
  }

  @Test
  fun stopLocationTrackingStopsTracking() = runTest(testDispatcher) {
    locationService.startLocationTracking()

    locationService.stopLocationTracking()

    assertFalse(locationService.isLocationTrackingActive())
  }

  @Test
  fun deviceLocationEmitsTrackedLocations() = runTest(testDispatcher) {
    locationService.deviceLocation.test {
      locationService.startLocationTracking()

      locator.locationUpdates.emit(
        location(
          latitude = 40.0,
          longitude = -105.0,
          accuracy = 5.0,
        ),
      )
      assertEquals(
        DeviceLocation(
          longitude = -105.0,
          latitude = 40.0,
          accuracy = 5.0,
        ),
        awaitItem(),
      )

      locator.locationUpdates.emit(
        location(
          latitude = 41.0,
          longitude = -106.0,
          accuracy = 3.0,
        ),
      )
      assertEquals(
        DeviceLocation(
          longitude = -106.0,
          latitude = 41.0,
          accuracy = 3.0,
        ),
        awaitItem(),
      )
    }
  }

  private fun location(
    latitude: Double,
    longitude: Double,
    accuracy: Double,
  ) = Location(
    coordinates = Coordinates(
      latitude = latitude,
      longitude = longitude,
    ),
    accuracy = accuracy,
    azimuth = null,
    speed = null,
    mslAltitude = null,
    ellipsoidalAltitude = null,
    timestampMillis = 0L,
  )

  private class FakeLocator : Locator {

    override val locationUpdates = MutableSharedFlow<Location>()

    val trackRequests = mutableListOf<LocationRequest>()

    var currentLocation: Location? = null

    override suspend fun lastLocation(priority: Priority) = currentLocation

    override suspend fun isAvailable() = true

    override suspend fun current(priority: Priority) = checkNotNull(currentLocation)

    override suspend fun track(request: LocationRequest): MutableSharedFlow<Location> {
      trackRequests += request
      return locationUpdates
    }

    override fun stopTracking() = Unit
  }
}
