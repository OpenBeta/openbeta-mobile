package io.openbeta.features.climb.edit

import kotlinx.serialization.Serializable

@Serializable
enum class EditClimbContentType {
  Description,
  Location,
  Protection,
}
