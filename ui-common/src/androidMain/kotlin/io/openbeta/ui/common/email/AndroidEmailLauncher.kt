package io.openbeta.ui.common.email

import android.content.Intent
import androidx.core.net.toUri
import com.github.michaelbull.result.onErr
import io.openbeta.ui.common.intent.IntentLauncher
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr

internal class AndroidEmailLauncher(
  private val intentLauncher: IntentLauncher,
) : EmailLauncher {

  override suspend fun launchEmailClient(
    subject: String,
    recipient: String,
  ): ErrorOr<Unit> {
    log.i { "Opening email client for recipient $recipient with subject $subject" }

    val intent = Intent(Intent.ACTION_SENDTO, "mailto:".toUri())
      .putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
      .putExtra(Intent.EXTRA_SUBJECT, subject)
    return intentLauncher.launchIntent(Intent.createChooser(intent, "Send Feedback"))
      .onErr { log.e { "Failed to open email client" } }
  }
}
