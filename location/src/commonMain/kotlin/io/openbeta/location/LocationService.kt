package io.openbeta.location

import kotlinx.coroutines.flow.Flow

/**
 * Service for getting the location of the device.
 */
interface LocationService {

  /**
   * Flow of the location of the device. Only emits while location tracking is active.
   */
  val deviceLocation: Flow<DeviceLocation>

  /**
   * @return the current location of the device, or null if it is not available.
   */
  suspend fun getLastKnownLocation(): DeviceLocation?

  /**
   * @return true if location tracking is active.
   */
  suspend fun isLocationTrackingActive(): Boolean

  /**
   * Starts emitting location updates to [deviceLocation].
   */
  suspend fun startLocationTracking()

  /**
   * Stops emitting location updates to [deviceLocation].
   */
  suspend fun stopLocationTracking()
}
