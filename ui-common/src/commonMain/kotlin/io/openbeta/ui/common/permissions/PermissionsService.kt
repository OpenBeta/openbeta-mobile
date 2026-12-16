package io.openbeta.ui.common.permissions

import io.openbeta.util.common.result.ErrorOr

/**
 * Service to request system permissions.
 */
interface PermissionsService {

  /**
   * Request precise location permission if it is not already granted.
   */
  suspend fun requestLocationPermission(): ErrorOr<Unit>

  /**
   * @return true if location permissions are granted, false otherwise.
   */
  suspend fun isLocationPermissionGranted(): Boolean

  /**
   * @return true if the user has denied location permissions.
   */
  suspend fun isLocationPermissionDenied(): Boolean
}
