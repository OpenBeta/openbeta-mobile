package io.openbeta.features.imageviewer

import androidx.compose.runtime.Immutable

@Immutable
data class ImageViewerViewState(
  val index: Int,
  val uiVisible: Boolean = false,
)
