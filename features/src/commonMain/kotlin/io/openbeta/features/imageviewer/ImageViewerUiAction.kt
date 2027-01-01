package io.openbeta.features.imageviewer

import io.openbeta.data.media.Image
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface ImageViewerUiAction : UiAction {
  data object BackClick : ImageViewerUiAction

  data class TagClick(val tag: Image.Tag) : ImageViewerUiAction

  data class UsernameClick(
    val userId: String,
    val username: String,
  ) : ImageViewerUiAction

  data object ScreenClick : ImageViewerUiAction
}
