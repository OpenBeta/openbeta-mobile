package io.openbeta.featureflags

/**
 * Toggles for features that are still in development.
 *
 * @property displayName name of the flag shown to developers.
 * @property defaultValue whether the flag is enabled until it is toggled.
 */
@Suppress("UndocumentedPublicProperty")
enum class FeatureFlag(
  val displayName: String,
  val defaultValue: Boolean,
) {
  PitchEditing(
    displayName = "Pitch editing",
    defaultValue = false,
  ),
  Terrain(
    displayName = "3D terrain",
    defaultValue = false,
  ),
}
