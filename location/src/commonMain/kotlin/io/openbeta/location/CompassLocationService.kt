package io.openbeta.location

import dev.jordond.compass.Location
import dev.jordond.compass.Priority
import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.LocationRequest
import dev.jordond.compass.geolocation.currentLocationOrNull
import io.openbeta.util.common.log.log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext

private const val LOCATION_UPDATE_INTERVAL = 10_000L

internal class CompassLocationService(
  private val geolocator: Geolocator,
) : LocationService {

  override val deviceLocation = geolocator.locationUpdates
    .map { it.toLocationUpdate() }
    .onEach { log.d { "User location update: $it" } }

  override suspend fun getLastKnownLocation() = withContext(Dispatchers.Default) {
    geolocator.currentLocationOrNull()?.toLocationUpdate()
  }

  override suspend fun startLocationTracking() {
    log.i { "Starting location tracking" }

    val request = LocationRequest(
      priority = Priority.HighAccuracy,
      interval = LOCATION_UPDATE_INTERVAL,
      ignoreAvailableCheck = true,
    )
    withContext(Dispatchers.Default) {
      geolocator.startTracking(request)
    }
  }

  override suspend fun stopLocationTracking() {
    log.i { "Stopping location tracking" }

    withContext(Dispatchers.Default) {
      geolocator.stopTracking()
    }
  }
}

private fun Location.toLocationUpdate() = DeviceLocation(
  latitude = coordinates.latitude,
  longitude = coordinates.longitude,
  accuracy = accuracy,
)
