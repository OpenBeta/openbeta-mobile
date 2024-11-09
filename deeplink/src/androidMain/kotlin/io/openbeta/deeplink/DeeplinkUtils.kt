package io.openbeta.deeplink

import android.content.Intent
import android.net.Uri

/**
 * Parses a [Deeplink] from an [Intent].
 *
 * @return The parsed [Deeplink] or null if the intent is not a deeplink.
 */
fun Intent.toDeeplink(): Deeplink? {
  val uri: Uri = data ?: return null

  return Deeplink(
    path = uri.pathSegments.first(),
    parameters = uri.pathSegments.drop(1),
  )
}
