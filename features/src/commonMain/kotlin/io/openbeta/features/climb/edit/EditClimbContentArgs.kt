package io.openbeta.features.climb.edit

import kotlinx.serialization.Serializable

@Serializable
internal data class EditClimbContentArgs(
  val id: String,
  val content: String,
  val type: EditClimbContentType,
)
