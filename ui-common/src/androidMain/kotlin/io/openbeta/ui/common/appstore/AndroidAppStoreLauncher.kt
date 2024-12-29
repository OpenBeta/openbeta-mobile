package io.openbeta.ui.common.appstore

import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.pm.PackageManager
import android.net.Uri
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.log.log
import openbeta.ui_common.generated.resources.Res
import openbeta.ui_common.generated.resources.common_urls_open_beta_google_play_store
import org.jetbrains.compose.resources.getString

internal class AndroidAppStoreLauncher(
  private val context: Context,
  private val packageManager: PackageManager,
  private val webLauncher: WebLauncher,
) : AppStoreLauncher {

  override suspend fun launchAppStore() {
    log.i { "Opening Google Play Store listing" }

    val uri = Uri.parse("market://details?id=io.openbeta")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    val url = getString(Res.string.common_urls_open_beta_google_play_store)

    intent.resolveActivity(packageManager)?.let {
      context.startActivity(intent.addFlags(FLAG_ACTIVITY_NEW_TASK))
    } ?: webLauncher.openUrl(url)
  }
}
