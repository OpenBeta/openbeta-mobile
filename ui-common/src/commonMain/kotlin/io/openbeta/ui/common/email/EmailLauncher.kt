package io.openbeta.ui.common.email

import io.openbeta.util.common.result.Result

/**
 * Launches the external email client.
 */
interface EmailLauncher {

  /**
   * Launch the email client with the given [subject] and [recipient].
   *
   * @param subject The subject line of the email.
   * @param recipient The email address of the recipient.
   * @return [Result] indicating if the email client was launched successfully.
   */
  suspend fun launchEmailClient(
    subject: String,
    recipient: String,
  ): Result<Unit>
}
