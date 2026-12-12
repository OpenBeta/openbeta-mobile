package io.openbeta.ui.common.map

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.location.Location
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

private const val APPLE_MAPS_URL = "http://maps.apple.com/"

internal class IosMapLauncher : MapLauncher {

  override fun openMap(
    location: Location,
    name: String,
  ): ErrorOr<Unit> {
    val url = NSURL(
      string = "$APPLE_MAPS_URL?ll=${location.latitude},${location.longitude}&q=$name",
    )
    val application = UIApplication.sharedApplication

    return if (application.canOpenURL(url)) {
      log.i { "Opening maps at location: $location" }
      application.openURL(url)
      Ok(Unit)
    } else {
      log.e { "Unable to open maps for location: $location" }
      Err(Error.AppNotFoundError)
    }
  }
}
