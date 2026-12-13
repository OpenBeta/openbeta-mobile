package io.openbeta.data.tick

/**
 * Values for a new tick or changes to an existing tick.
 *
 * @property tickId Id of the tick to update, or null when recording a new tick.
 * @property climbId Id of the climb. Required when recording a new tick.
 * @property climbName Display name of the climb.
 * @property dateClimbed Date the climb was climbed in epoch milliseconds.
 * @property grade Display grade of the climb.
 * @property style Style the climb was climbed in.
 * @property attemptType How the climb was ascended.
 * @property notes Notes about the tick.
 */
data class TickUpdate(
  val tickId: String? = null,
  val climbId: String?,
  val climbName: String,
  val dateClimbed: Long,
  val grade: String?,
  val style: TickStyle?,
  val attemptType: AttemptType?,
  val notes: String,
)
