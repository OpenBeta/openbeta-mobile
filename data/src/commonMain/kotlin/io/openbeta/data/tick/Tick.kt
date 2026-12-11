package io.openbeta.data.tick

data class Tick(
  val id: String,
  val climbId: String?,
  val isBoulder: Boolean,
  val userId: String,
  val userName: String,
  val userAvatar: String?,
  val name: String,
  val path: List<String>,
  val dateClimbed: Long,
  val grade: String?,
  val style: TickStyle?,
  val attemptType: AttemptType?,
  val notes: String,
)
