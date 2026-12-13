package io.openbeta.deeplink

import platform.Foundation.NSURL

/**
 * Parses a [Deeplink] from an [NSURL].
 *
 * @return The parsed [Deeplink] or null if the url has no path.
 */
fun NSURL.toDeeplink(): Deeplink? {
  val pathSegments = pathComponents
    ?.filterIsInstance<String>()
    ?.filter { it != "/" }
    .orEmpty()
  if (pathSegments.isEmpty()) return null

  return Deeplink(
    path = pathSegments.first(),
    parameters = pathSegments.drop(1),
  )
}
