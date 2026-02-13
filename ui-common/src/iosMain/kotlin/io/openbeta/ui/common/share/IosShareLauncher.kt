package io.openbeta.ui.common.share

import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.popoverPresentationController

internal class IosShareLauncher : ShareLauncher {

  override fun launchShareMenu(content: String): Result<Unit> {
    // Prepare the content to share
    val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController ?: run {
      log.e { "Unable to find root view controller for share menu" }
      return Result.failure(Error.AppNotFoundError)
    }

    val activityController = UIActivityViewController(
      activityItems = listOf(content),
      applicationActivities = null,
    )

    // Get the current view controller
    activityController.popoverPresentationController?.sourceView = rootViewController.view

    // Present the share sheet
    rootViewController.presentViewController(
      viewControllerToPresent = activityController,
      animated = true,
      completion = null,
    )

    return Result.success(Unit)
  }
}
