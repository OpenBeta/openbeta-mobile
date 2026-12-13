package io.openbeta.data.climb

/**
 * A single pitch of a multi-pitch [Climb].
 *
 * @property pitchNumber Position of the pitch in the climb.
 * @property description Description of the pitch.
 * @property length Length of the pitch in meters.
 * @property boltCount Number of bolts on the pitch.
 * @property grade Display grade of the pitch.
 * @property types Disciplines the pitch can be climbed in.
 */
data class Pitch(
  val pitchNumber: Int,
  val description: String,
  val length: Int?,
  val boltCount: Int?,
  val grade: String?,
  val types: List<Type>?,
)
