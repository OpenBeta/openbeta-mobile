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

/**
 * Parses an OAuth authorization code from an [Intent].
 * The expected URL format is: io.openbeta.app://callback?code=xxx
 *
 * @return The authorization code or null if the intent is not an auth callback.
 */
@Suppress("detekt:ReturnCount")
fun Intent.toAuthCode(): String? {
  if (action != ACTION_VIEW) return null
  val uri: Uri = data ?: return null

  // Check if this is an auth callback
  if (uri.scheme != "io.openbeta.app") return null
  if (uri.host != "callback") return null

  return uri.getQueryParameter("code")
}
