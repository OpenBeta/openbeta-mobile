package io.openbeta.data.climb

/**
 * A climb to be added to an area.
 *
 * @property name Display name of the climb.
 * @property types Disciplines the climb can be climbed in.
 * @property grade Grade of the climb in the grading system of the area, or null if ungraded.
 * @property length Length of the climb in meters, or null if unknown.
 * @property boltCount Number of bolts on the climb, or null if unknown.
 * @property fa First ascent of the climb.
 * @property description General description of the climb.
 * @property location Directions to the start of the climb.
 * @property protection Protection needed to climb it.
 * @property pitches Pitches of a multi-pitch climb, or empty for a single pitch climb.
 */
data class NewClimb(
  val name: String,
  val types: Set<Type>,
  val grade: String? = null,
  val length: Int? = null,
  val boltCount: Int? = null,
  val fa: String = "",
  val description: String = "",
  val location: String = "",
  val protection: String = "",
  val pitches: List<NewPitch> = emptyList(),
)

/**
 * A single pitch of a multi-pitch [NewClimb].
 *
 * @property pitchNumber Position of the pitch in the climb, starting at 1.
 * @property types Disciplines the pitch can be climbed in.
 * @property grade Grade of the pitch in the grading system of the area, or null if ungraded.
 */
data class NewPitch(
  val pitchNumber: Int,
  val types: Set<Type>,
  val grade: String? = null,
)
