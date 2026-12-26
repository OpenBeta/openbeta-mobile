package io.openbeta.ui.common.email

import android.content.Intent
import androidx.core.net.toUri
import com.github.michaelbull.result.onErr
import io.openbeta.ui.common.intent.IntentLauncher
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

internal class AndroidEmailLauncher(
  private val intentLauncher: IntentLauncher,
) : EmailLauncher {

  override suspend fun launchEmailClient(
    subject: StringResource,
    recipient: String,
  ): ErrorOr<Unit> {
    val subjectText = getString(subject)
    log.i { "Opening email client for recipient $recipient with subject $subjectText" }

    val intent = Intent(Intent.ACTION_SENDTO, "mailto:".toUri())
      .putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
      .putExtra(Intent.EXTRA_SUBJECT, subjectText)
    return intentLauncher.launchIntent(Intent.createChooser(intent, "Send Feedback"))
      .onErr { log.e { "Failed to open email client" } }
  }
}
