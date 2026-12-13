package io.openbeta.deeplink

/**
 * A deeplink into the app.
 *
 * @property path First path segment of the link, which determines the screen to open, e.g. "area".
 * @property parameters Remaining path segments of the link, e.g. the id of the area to open.
 */
data class Deeplink(
  val path: String,
  val parameters: List<String>,
)
