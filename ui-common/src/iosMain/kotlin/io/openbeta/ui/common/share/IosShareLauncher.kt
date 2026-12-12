package io.openbeta.ui.common.share

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.popoverPresentationController

internal class IosShareLauncher : ShareLauncher {

  override fun launchShareMenu(content: String): ErrorOr<Unit> {
    // Prepare the content to share
    val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController ?: run {
      log.e { "Unable to find root view controller for share menu" }
      return Err(Error.AppNotFoundError)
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

    return Ok(Unit)
  }
}
