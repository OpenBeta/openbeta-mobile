package io.openbeta.ui.common.intent

import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.pm.PackageManager
import android.net.vcn.VcnUnderlyingNetworkTemplate.MATCH_ANY
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr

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
   *
   * @return [Ok] if the [intent] was launched successfully, [Err] with
   * [Error.AppNotFoundError] if no activity can handle the intent.
   */
  fun launchIntent(intent: Intent): ErrorOr<Unit> =
    if (packageManager.queryIntentActivities(intent, MATCH_ANY).isEmpty()) {
      log.e { "Unable to resolve activity for intent: $intent" }
      Err(Error.AppNotFoundError)
    } else {
      context.startActivity(intent.addFlags(FLAG_ACTIVITY_NEW_TASK))
      Ok(Unit)
    }
}
