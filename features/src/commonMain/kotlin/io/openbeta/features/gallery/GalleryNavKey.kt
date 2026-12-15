package io.openbeta.features.gallery

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class GalleryNavKey(
  val id: String,
  val source: String,
) : NavKey
