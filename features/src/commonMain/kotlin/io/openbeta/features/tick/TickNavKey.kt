package io.openbeta.features.tick

import androidx.navigation3.runtime.NavKey
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.TickStyle
import kotlinx.serialization.Serializable

@Serializable
data class TickNavKey(
  val isEditing: Boolean,
  val tickId: String? = null,
  val date: Long,
  val climbId: String?,
  val climbName: String,
  val climbGrade: String?,
  val isBoulder: Boolean,
  val style: TickStyle? = null,
  val attemptType: AttemptType? = null,
  val notes: String = "",
) : NavKey
