package io.openbeta.ui.common.intent

import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.pm.PackageManager
import io.openbeta.util.common.log.log

/**
 * Opens Android [Intent]s in a new Activity.
 */
internal class IntentLauncher(
  private val context: Context,
  private val packageManager: PackageManager,
) {

  /**
   * Launches [intent] with the [FLAG_ACTIVITY_NEW_TASK] flag. This allows launching
   * an intent with the application context and it will be it's own task.
   */
  fun launchIntent(intent: Intent) = intent.resolveActivity(packageManager)?.let {
    context.startActivity(intent.addFlags(FLAG_ACTIVITY_NEW_TASK))
  } ?: log.e { "Unable to resolve activity for intent: $intent" }
}
