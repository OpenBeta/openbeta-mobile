package io.openbeta.features.gallery

import io.openbeta.features.imageviewer.ImageViewerNavKey

internal class GalleryNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToImageViewer: (ImageViewerNavKey) -> Unit,
) {
  fun goBack() = onGoBack()

  fun goToImageViewer(
    id: String,
    source: String,
    index: Int,
  ) = onGoToImageViewer(
    ImageViewerNavKey(
      id = id,
      source = source,
      index = index,
    ),
  )
}
