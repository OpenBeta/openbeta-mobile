package io.openbeta.ui.common.web

import platform.Foundation.NSURL
import platform.UIKit.UIApplication

internal class IosWebLauncher : WebLauncher {

  override fun openUrl(url: String) {
    val nsUrl = NSURL(string = url)
    UIApplication.sharedApplication().openURL(
      url = nsUrl,
      options = emptyMap<Any?, String>(),
      completionHandler = null,
    )
  }
}
