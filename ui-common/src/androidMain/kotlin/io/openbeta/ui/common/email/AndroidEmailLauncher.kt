package io.openbeta.ui.common.email

import android.content.Intent
import android.net.Uri
import io.openbeta.ui.common.intent.IntentLauncher
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.onFailure

internal class AndroidEmailLauncher(
  private val intentLauncher: IntentLauncher,
) : EmailLauncher {

  override suspend fun launchEmailClient(
    subject: String,
    recipient: String,
  ): Result<Unit> {
    log.i { "Opening email client for recipient $recipient with subject $subject" }

    val uri = Uri.parse("mailto:")
    val intent = Intent(Intent.ACTION_SENDTO, uri)
      .putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
      .putExtra(Intent.EXTRA_SUBJECT, subject)
    return intentLauncher.launchIntent(Intent.createChooser(intent, "Send Feedback"))
      .onFailure { log.e { "Failed to open email client" } }
  }
}
