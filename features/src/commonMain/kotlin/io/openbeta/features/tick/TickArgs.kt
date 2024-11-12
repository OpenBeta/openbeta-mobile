package io.openbeta.features.tick

import io.openbeta.data.climb.Type
import kotlinx.serialization.Serializable

@Serializable
internal data class TickArgs(
  val climbId: String,
  val climbName: String,
  val climbGrade: String?,
  val climbType: Type,
)
