package io.openbeta.features.gallery

internal sealed interface GalleryUiAction {

  data object BackClick : GalleryUiAction

  data class ImageClick(val index: Int) : GalleryUiAction

  data object AddImageClick : GalleryUiAction
}
