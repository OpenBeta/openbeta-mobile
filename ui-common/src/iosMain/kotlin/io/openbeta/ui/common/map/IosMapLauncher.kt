package io.openbeta.ui.common.map

import io.openbeta.data.location.Location
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

private const val APPLE_MAPS_URL = "http://maps.apple.com/"

internal class IosMapLauncher : MapLauncher {

  override fun openMap(
    location: Location,
    name: String,
  ): Result<Unit> {
    val url = NSURL(
      string = "$APPLE_MAPS_URL?ll=${location.latitude},${location.longitude}&q=$name",
    )
    val application = UIApplication.sharedApplication

    return if (application.canOpenURL(url)) {
      log.i { "Opening maps at location: $location" }
      application.openURL(url)
      Result.success(Unit)
    } else {
      log.e { "Unable to open maps for location: $location" }
      Result.failure(Error.AppNotFoundError)
    }
  }
}
