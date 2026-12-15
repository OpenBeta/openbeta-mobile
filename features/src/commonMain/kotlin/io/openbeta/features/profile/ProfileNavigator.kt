package io.openbeta.features.profile

import io.openbeta.features.area.AreaScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.imageviewer.ImageViewerScreen

internal class ProfileNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToImageViewer: (ImageViewerScreen) -> Unit,
  private val onGoToArea: (AreaScreen) -> Unit,
  private val onGoToClimb: (ClimbScreen) -> Unit,
  private val onGoToGallery: (String) -> Unit,
  private val onGoToLogbook: (String) -> Unit,
) {
  fun goBack() = onGoBack()

  fun goToImageViewer(
    id: String,
    source: String,
    index: Int,
  ) = onGoToImageViewer(ImageViewerScreen(id = id, source = source, index = index))

  fun goToArea(
    id: String,
    name: String,
    path: List<String>,
  ) = onGoToArea(AreaScreen(id = id, name = name, path = path))

  fun goToClimb(
    id: String,
    name: String,
    path: List<String>,
  ) = onGoToClimb(ClimbScreen(id = id, name = name, path = path))

  fun goToGallery(userId: String) = onGoToGallery(userId)

  fun goToLogbook(userId: String) = onGoToLogbook(userId)
}
