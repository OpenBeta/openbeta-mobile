package io.openbeta.features.area.edit

import kotlinx.serialization.Serializable

@Serializable
enum class EditAreaContentType {
  Description,
  Location,
}

internal data class EditAreaContentArgs(
  val id: String,
  val content: String,
  val type: EditAreaContentType,
)
