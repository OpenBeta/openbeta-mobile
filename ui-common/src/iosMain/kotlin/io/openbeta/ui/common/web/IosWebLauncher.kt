package io.openbeta.ui.common.web

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

internal class IosWebLauncher : WebLauncher {

  override fun openUrl(url: String): ErrorOr<Unit> {
    val nsUrl = NSURL(string = url)
    val application = UIApplication.sharedApplication

    return if (application.canOpenURL(nsUrl)) {
      log.i { "Opening url: $url" }
      application.openURL(
        url = nsUrl,
        options = emptyMap<Any?, String>(),
        completionHandler = null,
      )
      Ok(Unit)
    } else {
      log.e { "Unable to open url: $url" }
      Err(Error.AppNotFoundError)
    }
  }
}
