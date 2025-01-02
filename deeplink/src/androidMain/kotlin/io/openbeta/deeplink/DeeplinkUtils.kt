package io.openbeta.deeplink

import android.content.Intent
import android.content.Intent.ACTION_VIEW
import android.net.Uri

/**
 * Parses a [Deeplink] from an [Intent].
 *
 * @return The parsed [Deeplink] or null if the intent is not a deeplink.
 */
@Suppress("detekt:ReturnCount")
fun Intent.toDeeplink(): Deeplink? {
  if (action != ACTION_VIEW) return null
  val uri: Uri = data ?: return null

  return Deeplink(
    path = uri.pathSegments.first(),
    parameters = uri.pathSegments.drop(1),
  )
}
