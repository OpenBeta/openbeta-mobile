package io.openbeta.ui.common.permissions

import dev.icerock.moko.permissions.DeniedAlwaysException
import dev.icerock.moko.permissions.DeniedException
import dev.icerock.moko.permissions.PermissionsController
import dev.icerock.moko.permissions.RequestCanceledException
import dev.icerock.moko.permissions.location.LocationPermission
import io.openbeta.util.common.error.Error.SystemPermissionDeniedError
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

/**
 * Moko backed permissions service.
 */
@Suppress("detekt:StringLiteralDuplication")
internal class MokoPermissionsService(
  private val permissionsController: PermissionsController,
) : PermissionsService {

  override suspend fun isLocationPermissionGranted() = permissionsController.isPermissionGranted(LocationPermission)

  override suspend fun requestLocationPermission() = try {
    log.i { "Requesting location permission" }

    permissionsController.providePermission(LocationPermission)

    Result.success(Unit)
  } catch (e: DeniedAlwaysException) {
    log.w(e) { "Location Permission Denied" }

    Result.failure(SystemPermissionDeniedError)
  } catch (e: DeniedException) {
    log.w(e) { "Location Permission Denied" }

    Result.failure(SystemPermissionDeniedError)
  } catch (e: RequestCanceledException) {
    log.w(e) { "Location Permission Denied" }

    Result.failure(SystemPermissionDeniedError)
  }
}
