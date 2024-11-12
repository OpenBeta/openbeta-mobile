package io.openbeta.data.remote.tick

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
