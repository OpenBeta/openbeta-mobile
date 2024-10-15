package io.openbeta.ui.common.share

import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.popoverPresentationController

internal class IosShareLauncher : ShareLauncher {

  override fun launchShareMenu(content: String) {
    // Prepare the content to share
    val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController
    val activityController = UIActivityViewController(
      activityItems = listOf(content),
      applicationActivities = null,
    )

    // Get the current view controller
    activityController.popoverPresentationController?.sourceView = rootViewController?.view

    // Present the share sheet
    rootViewController?.presentViewController(
      viewControllerToPresent = activityController,
      animated = true,
      completion = null,
    )
  }
}
