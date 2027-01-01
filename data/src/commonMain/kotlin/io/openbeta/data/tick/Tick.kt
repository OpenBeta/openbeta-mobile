package io.openbeta.data.tick

/**
 * A user's record of climbing a climb.
 *
 * @property id Unique id of the tick.
 * @property climbId Id of the climb, or null if the climb could not be found.
 * @property isBoulder True if the tick was recorded with the [TickStyle.Boulder] style.
 * @property userId Id of the user who recorded the tick.
 * @property userDisplayName Full name of the user who recorded the tick, or null if they haven't set one.
 * @property username Username of the user who recorded the tick.
 * @property userAvatar Url of the profile image of the user who recorded the tick.
 * @property name Display name of the climb.
 * @property path Names of the areas from the root area down to the area the climb is in.
 * @property dateClimbed Date the climb was climbed in epoch milliseconds.
 * @property grade Display grade of the climb.
 * @property style Style the climb was climbed in.
 * @property attemptType How the climb was ascended.
 * @property notes Notes the user added to the tick.
 */
data class Tick(
  val id: String,
  val climbId: String?,
  val isBoulder: Boolean,
  val userId: String,
  val userDisplayName: String?,
  val username: String,
  val userAvatar: String?,
  val name: String,
  val path: List<String>,
  val dateClimbed: Long,
  val grade: String?,
  val style: TickStyle?,
  val attemptType: AttemptType?,
  val notes: String,
)
