package io.openbeta.features.testfixtures

import io.openbeta.location.DeviceLocation
import io.openbeta.location.LocationService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * [LocationService] that always reports [lastKnownLocation].
 */
class FakeLocationService(
  private val lastKnownLocation: DeviceLocation? = null,
) : LocationService {

  /**
   * Whether location tracking is running.
   */
  var trackingActive = false

  override val deviceLocation: Flow<DeviceLocation> = emptyFlow()

  override suspend fun getLastKnownLocation(): DeviceLocation? = lastKnownLocation

  override suspend fun isLocationTrackingActive(): Boolean = trackingActive

  override suspend fun startLocationTracking() {
    trackingActive = true
  }

  override suspend fun stopLocationTracking() {
    trackingActive = false
  }
}
