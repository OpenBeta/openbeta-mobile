package io.openbeta.features.climb.edit

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class EditClimbDetailsNavKey(
  val id: String,
  val height: Int?,
  val pitchCount: Int,
  val isBoulder: Boolean,
) : NavKey
