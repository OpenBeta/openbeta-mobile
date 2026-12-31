package io.openbeta.features.addimage

import androidx.navigation3.runtime.NavKey
import io.openbeta.data.media.MediaEntityType
import kotlinx.serialization.Serializable

@Serializable
data class AddImageNavKey(
  val entityId: String,
  val entityType: MediaEntityType,
) : NavKey
