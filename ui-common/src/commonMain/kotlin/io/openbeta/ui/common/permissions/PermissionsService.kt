package io.openbeta.ui.common.permissions

import io.openbeta.util.common.result.Result

/**
 * Service to request system permissions.
 */
interface PermissionsService {

  /**
   * Request precise location permission if it is not already granted.
   */
  suspend fun requestLocationPermission(): Result<Unit>

  /**
   * @return true if location permissions are granted, false otherwise.
   */
  suspend fun isLocationPermissionGranted(): Boolean
}
