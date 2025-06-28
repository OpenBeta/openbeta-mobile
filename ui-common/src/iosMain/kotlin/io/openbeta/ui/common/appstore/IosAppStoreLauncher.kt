package io.openbeta.ui.common.appstore

import io.openbeta.util.common.log.log
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

class IosAppStoreLauncher() : AppStoreLauncher {

  override suspend fun launchAppStore() {
    log.i { "Opening Apple App Store listing" }

    UIApplication.sharedApplication().openURL(
      url = NSURL(string = "itms-apps://apps.apple.com/app/io.openbeta"),
      options = emptyMap<Any?, String>(),
      completionHandler = null,
    )
  }
}
