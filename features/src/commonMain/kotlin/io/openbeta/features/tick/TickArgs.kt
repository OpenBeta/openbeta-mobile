package io.openbeta.features.tick

import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.TickStyle
import kotlinx.serialization.Serializable

@Serializable
internal data class TickArgs(
  val editing: Boolean,
  val tickId: String?,
  val date: Long,
  val climbId: String?,
  val climbName: String,
  val climbGrade: String?,
  val style: TickStyle?,
  val attemptType: AttemptType?,
  val isBoulder: Boolean,
  val notes: String,
)
