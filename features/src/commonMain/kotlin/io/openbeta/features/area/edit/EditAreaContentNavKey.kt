package io.openbeta.features.area.edit

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class EditAreaContentNavKey(
  val id: String,
  val content: String,
  val type: EditAreaContentType,
) : NavKey
