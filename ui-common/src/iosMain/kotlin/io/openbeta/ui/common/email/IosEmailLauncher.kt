package io.openbeta.ui.common.email

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import platform.Foundation.NSCharacterSet
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.URLQueryAllowedCharacterSet
import platform.Foundation.stringByAddingPercentEncodingWithAllowedCharacters
import platform.UIKit.UIApplication

class IosEmailLauncher : EmailLauncher {

  override suspend fun launchEmailClient(
    subject: StringResource,
    recipient: String,
  ): ErrorOr<Unit> {
    val subjectText = getString(subject)
    log.i { "Opening email client for recipient $recipient with subject $subjectText" }

    val encodedSubject = (subjectText as NSString).stringByAddingPercentEncodingWithAllowedCharacters(
      NSCharacterSet.URLQueryAllowedCharacterSet,
    ) ?: run {
      log.e { "Failed to encode email subject" }
      return Err(Error.InputValidationError)
    }

    val mailto = "mailto:$recipient?subject=$encodedSubject"
    val url = NSURL.URLWithString(mailto)
    return when {
      url == null -> {
        log.e { "Invalid mailto url $mailto" }
        Err(Error.InputValidationError)
      }

      !UIApplication.sharedApplication.canOpenURL(url) -> {
        log.e { "No email client available for url: $mailto" }
        Err(Error.AppNotFoundError)
      }

      else -> {
        UIApplication.sharedApplication.openURL(
          url = url,
          options = emptyMap<Any?, String>(),
          completionHandler = null,
        )
        Ok(Unit)
      }
    }
  }
}
