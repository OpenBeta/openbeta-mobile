package io.openbeta.features.gallery

import io.openbeta.features.imageviewer.ImageViewerNavKey

internal class GalleryNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToImageViewer: (ImageViewerNavKey) -> Unit,
) {
  fun goBack() = onGoBack()

  fun goToImageViewer(imageViewerScreen: ImageViewerNavKey) = onGoToImageViewer(imageViewerScreen)
}
