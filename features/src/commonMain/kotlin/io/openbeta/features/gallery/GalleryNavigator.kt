package io.openbeta.features.gallery

import io.openbeta.features.imageviewer.ImageViewerScreen

internal class GalleryNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToImageViewer: (ImageViewerScreen) -> Unit,
) {
  fun goBack() = onGoBack()

  fun goToImageViewer(imageViewerScreen: ImageViewerScreen) = onGoToImageViewer(imageViewerScreen)
}
