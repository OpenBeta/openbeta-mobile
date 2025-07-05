package io.openbeta.ui.common.email

import io.openbeta.util.common.log.log
import platform.Foundation.NSCharacterSet
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.URLQueryAllowedCharacterSet
import platform.Foundation.stringByAddingPercentEncodingWithAllowedCharacters
import platform.UIKit.UIApplication

class IosEmailLauncher : EmailLauncher {

  override suspend fun launchEmailClient(
    subject: String,
    recipient: String,
  ) {
    log.i { "Opening email client for recipient $recipient with subject $subject" }

    val encodedSubject = checkNotNull(
      (subject as NSString).stringByAddingPercentEncodingWithAllowedCharacters(
        NSCharacterSet.URLQueryAllowedCharacterSet,
      ),
    ) { "Failed to encode subject" }

    val mailto = "mailto:$recipient?subject=$encodedSubject"
    val url = checkNotNull(NSURL.URLWithString(mailto)) { "Invalid mailto url $mailto" }

    UIApplication.sharedApplication.openURL(
      url = url,
      options = emptyMap<Any?, String>(),
      completionHandler = null,
    )
  }
}
