package io.openbeta.ui.common.web

import android.content.Intent
import android.content.Intent.ACTION_VIEW
import androidx.core.net.toUri
import io.openbeta.ui.common.intent.IntentLauncher
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.onFailure

internal class AndroidWebLauncher(
  private val intentLauncher: IntentLauncher,
) : WebLauncher {

  override fun openUrl(url: String): Result<Unit> {
    log.i { "Opening url: $url" }

    val intent = Intent(ACTION_VIEW, url.toUri())
    return intentLauncher.launchIntent(intent)
      .onFailure { log.e { "Failed to open url: $url" } }
  }
}
