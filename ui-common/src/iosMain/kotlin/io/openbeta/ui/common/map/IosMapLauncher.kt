package io.openbeta.ui.common.map

import io.openbeta.data.location.Location
import io.openbeta.util.common.log.log
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

private const val APPLE_MAPS_URL = "http://maps.apple.com/"

internal class IosMapLauncher : MapLauncher {

  override fun openMap(
    location: Location,
    name: String,
  ) {
    val url = NSURL(
      string = "$APPLE_MAPS_URL?ll=${location.latitude},${location.longitude}&q=$name",
    )
    if (UIApplication.sharedApplication.canOpenURL(url)) {
      log.e { "Unable to open maps for location: $location" }

      UIApplication.sharedApplication.openURL(url)
    }
  }
}
