package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.ui.common.email.EmailLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr

/**
 * [EmailLauncher] that records the recipients of launched emails.
 */
class FakeEmailLauncher : EmailLauncher {

  /**
   * Recipients of launched emails, oldest first.
   */
  val recipients = mutableListOf<String>()

  /**
   * Error returned instead of launching an email while set.
   */
  var error: Error? = null

  override suspend fun launchEmailClient(
    subject: String,
    recipient: String,
  ): ErrorOr<Unit> {
    error?.let { return Err(it) }
    recipients += recipient
    return Ok(Unit)
  }
}
