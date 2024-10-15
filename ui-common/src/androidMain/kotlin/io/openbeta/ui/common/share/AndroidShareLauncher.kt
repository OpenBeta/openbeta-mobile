package io.openbeta.ui.common.share

import android.content.Intent
import io.openbeta.ui.common.intent.IntentLauncher

internal class AndroidShareLauncher(
  private val intentLauncher: IntentLauncher,
) : ShareLauncher {

  override fun launchShareMenu(content: String) {
    val intent = Intent()
      .setAction(Intent.ACTION_SEND)
      .putExtra(Intent.EXTRA_TEXT, content)
      .setType("text/plain")

    val chooser = Intent.createChooser(intent, "Share via")
    intentLauncher.launchIntent(chooser)
  }
}
