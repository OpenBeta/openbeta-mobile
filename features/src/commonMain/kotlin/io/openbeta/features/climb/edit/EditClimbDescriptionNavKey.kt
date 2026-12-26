package io.openbeta.features.climb.edit

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class EditClimbDescriptionNavKey(
  val climbId: String,
  val description: String,
) : NavKey
