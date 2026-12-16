package io.openbeta.ui.common.permissions

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import dev.icerock.moko.permissions.DeniedAlwaysException
import dev.icerock.moko.permissions.DeniedException
import dev.icerock.moko.permissions.PermissionState
import dev.icerock.moko.permissions.PermissionsController
import dev.icerock.moko.permissions.RequestCanceledException
import dev.icerock.moko.permissions.location.LocationPermission
import io.openbeta.util.common.error.Error.SystemPermissionDeniedError
import io.openbeta.util.common.log.log

private val DENIED_STATES = setOf(
  PermissionState.Denied,
  PermissionState.DeniedAlways,
)

/**
 * Moko backed permissions service.
 */
@Suppress("detekt:StringLiteralDuplication")
internal class MokoPermissionsService(
  private val permissionsController: PermissionsController,
) : PermissionsService {

  override suspend fun isLocationPermissionGranted() = permissionsController.isPermissionGranted(LocationPermission)

  override suspend fun isLocationPermissionDenied() =
    permissionsController.getPermissionState(LocationPermission) in DENIED_STATES

  override suspend fun requestLocationPermission() = try {
    log.i { "Requesting location permission" }

    permissionsController.providePermission(LocationPermission)

    Ok(Unit)
  } catch (e: DeniedAlwaysException) {
    log.w(e) { "Location Permission Denied" }

    Err(SystemPermissionDeniedError)
  } catch (e: DeniedException) {
    log.w(e) { "Location Permission Denied" }

    Err(SystemPermissionDeniedError)
  } catch (e: RequestCanceledException) {
    log.w(e) { "Location Permission Denied" }

    Err(SystemPermissionDeniedError)
  }
}
