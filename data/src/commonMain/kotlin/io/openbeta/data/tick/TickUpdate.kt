package io.openbeta.data.tick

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
