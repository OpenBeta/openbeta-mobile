package io.openbeta.features.gallery

import io.openbeta.data.media.MediaEntityType
import io.openbeta.features.addimage.AddImageNavKey
import io.openbeta.features.imageviewer.ImageViewerNavKey

internal class GalleryNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToAddImage: (AddImageNavKey) -> Unit,
  private val onGoToImageViewer: (ImageViewerNavKey) -> Unit,
) {
  fun goBack() = onGoBack()

  fun goToAddImage(
    id: String,
    entityType: MediaEntityType,
  ) = onGoToAddImage(
    AddImageNavKey(
      entityId = id,
      entityType = entityType,
    ),
  )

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
