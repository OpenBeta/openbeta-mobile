package io.openbeta.data.remote.tick

/**
 * A user's record of climbing a climb, as sent to the api.
 *
 * @property climbId Id of the climb.
 * @property userId Id of the user who recorded the tick.
 * @property name Display name of the climb.
 * @property grade Display grade of the climb.
 * @property dateClimbed Date the climb was climbed in epoch milliseconds.
 * @property style Name of the style the climb was climbed in.
 * @property attemptType Name of how the climb was ascended.
 * @property notes Notes the user added to the tick.
 */
data class Tick(
  val climbId: String,
  val userId: String,
  val name: String,
  val grade: String?,
  val dateClimbed: Long,
  val style: String?,
  val attemptType: String?,
  val notes: String,
)
