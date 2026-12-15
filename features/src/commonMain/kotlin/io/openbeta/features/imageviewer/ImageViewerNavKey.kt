package io.openbeta.features.imageviewer

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class ImageViewerNavKey(
  val id: String,
  val source: String,
  val index: Int,
) : NavKey
