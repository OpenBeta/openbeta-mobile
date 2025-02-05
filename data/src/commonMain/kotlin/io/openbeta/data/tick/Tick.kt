package io.openbeta.data.tick

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class Tick(
  val id: String,
  val climbId: String?,
  val isBoulder: Boolean,
  val userId: String,
  val userName: String,
  val userAvatar: String?,
  val name: String,
  val path: ImmutableList<String>,
  val dateClimbed: Long,
  val grade: String?,
  val style: TickStyle?,
  val attemptType: AttemptType?,
  val notes: String,
)
