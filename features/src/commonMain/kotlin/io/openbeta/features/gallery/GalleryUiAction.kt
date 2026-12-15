package io.openbeta.features.gallery

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface GalleryUiAction : UiAction {

  data object BackClick : GalleryUiAction

  data class ImageClick(val index: Int) : GalleryUiAction

  data object AddImageClick : GalleryUiAction
}
