package io.openbeta.ui.common.email

import io.openbeta.util.common.result.ErrorOr
import org.jetbrains.compose.resources.StringResource

/**
 * Launches the external email client.
 */
interface EmailLauncher {

  /**
   * Launch the email client with the given [subject] and [recipient].
   *
   * @param subject The subject line of the email.
   * @param recipient The email address of the recipient.
   * @return [ErrorOr] indicating if the email client was launched successfully.
   */
  suspend fun launchEmailClient(
    subject: StringResource,
    recipient: String,
  ): ErrorOr<Unit>
}
