package io.openbeta.ui.common.web

import android.content.Intent
import android.content.Intent.ACTION_VIEW
import androidx.core.net.toUri
import io.openbeta.ui.common.intent.IntentLauncher
import io.openbeta.util.common.log.log

internal class AndroidWebLauncher(
  private val intentLauncher: IntentLauncher,
) : WebLauncher {

  override fun openUrl(url: String) {
    log.i { "Opening url: $url" }

    val intent = Intent(ACTION_VIEW, url.toUri())
    intentLauncher.launchIntent(intent)
  }
}
