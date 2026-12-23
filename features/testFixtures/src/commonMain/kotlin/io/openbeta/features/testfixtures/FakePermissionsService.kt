package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.ui.common.permissions.PermissionsService
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr

/**
 * [PermissionsService] that starts without a decision about the location permission.
 */
class FakePermissionsService : PermissionsService {

  /**
   * Whether the user already granted the location permission.
   */
  var locationPermissionGranted = false

  /**
   * Whether the user already denied the location permission.
   */
  var locationPermissionDenied = false

  /**
   * Error returned by a permission request while set.
   */
  var requestError: Error? = null

  /**
   * Number of times the location permission was requested.
   */
  var requestCount = 0
    private set

  override suspend fun requestLocationPermission(): ErrorOr<Unit> {
    requestCount++
    return requestError?.let { Err(it) } ?: Ok(Unit)
  }

  override suspend fun isLocationPermissionGranted(): Boolean = locationPermissionGranted

  override suspend fun isLocationPermissionDenied(): Boolean = locationPermissionDenied
}
