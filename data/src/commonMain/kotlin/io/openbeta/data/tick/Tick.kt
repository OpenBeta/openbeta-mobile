package io.openbeta.data.tick

data class Tick(
  val id: String,
  val climbId: String,
  val name: String,
  val dateClimbed: Long,
  val grade: String?,
  val style: TickStyle?,
  val attemptType: AttemptType?,
  val notes: String,
)
