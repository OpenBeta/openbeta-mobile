package io.openbeta.location

import kotlinx.coroutines.flow.Flow

interface LocationService {

  val deviceLocation: Flow<DeviceLocation>

  suspend fun getLastKnownLocation(): DeviceLocation?

  suspend fun isLocationTrackingActive(): Boolean

  suspend fun startLocationTracking()

  suspend fun stopLocationTracking()
}
