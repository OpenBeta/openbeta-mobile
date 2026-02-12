package io.openbeta.features.imageviewer

import io.openbeta.data.media.Image

internal sealed interface ImageViewerUiAction {
  data object BackClick : ImageViewerUiAction

  data class TagClick(val tag: Image.Tag) : ImageViewerUiAction

  data class UsernameClick(val userId: String) : ImageViewerUiAction

  data object ScreenClick : ImageViewerUiAction
}
