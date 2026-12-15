package io.openbeta.features.climb.edit

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class EditClimbContentNavKey(
  val id: String,
  val content: String,
  val type: EditClimbContentType,
) : NavKey
