package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.ui.common.email.EmailLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import org.jetbrains.compose.resources.StringResource

/**
 * [EmailLauncher] that records launched emails.
 */
class FakeEmailLauncher : EmailLauncher {

  /**
   * Emails that were launched, oldest first.
   */
  val emails = mutableListOf<Email>()

  /**
   * Error returned instead of launching an email while set.
   */
  var error: Error? = null

  override suspend fun launchEmailClient(
    subject: StringResource,
    recipient: String,
  ): ErrorOr<Unit> {
    error?.let { return Err(it) }
    emails += Email(
      subject = subject,
      recipient = recipient,
    )
    return Ok(Unit)
  }

  /**
   * Arguments of a [launchEmailClient] call.
   *
   * @property subject Subject line of the email.
   * @property recipient Address the email is sent to.
   */
  data class Email(
    val subject: StringResource,
    val recipient: String,
  )
}
