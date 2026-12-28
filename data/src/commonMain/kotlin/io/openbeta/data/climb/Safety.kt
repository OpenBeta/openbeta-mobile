package io.openbeta.data.climb

/**
 * Rating of how well a climb can be protected.
 *
 * @property displayName Rating formatted for display.
 */
@Suppress("UndocumentedPublicProperty")
enum class Safety(
  val displayName: String,
) {
  PG("PG"),
  PG13("PG13"),
  RUNOUT("Runout"),
  TERRAIN("Terrain"),
  R("R"),
  X("X"),
}
