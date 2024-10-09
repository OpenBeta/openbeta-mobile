package io.openbeta.ui.common.web

import android.content.Intent
import android.content.Intent.ACTION_VIEW
import android.net.Uri
import io.openbeta.ui.common.intent.IntentLauncher

internal class AndroidWebLauncher(
  private val intentLauncher: IntentLauncher,
) : WebLauncher {

  override fun openUrl(url: String) {
    val intent = Intent(ACTION_VIEW, Uri.parse(url))
    intentLauncher.launchIntent(intent)
  }
}
