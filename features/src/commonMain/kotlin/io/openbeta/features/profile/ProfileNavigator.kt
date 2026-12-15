package io.openbeta.features.profile

import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.imageviewer.ImageViewerNavKey

internal class ProfileNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToImageViewer: (ImageViewerNavKey) -> Unit,
  private val onGoToArea: (AreaNavKey) -> Unit,
  private val onGoToClimb: (ClimbScreen) -> Unit,
  private val onGoToGallery: (String) -> Unit,
  private val onGoToLogbook: (String) -> Unit,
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

  fun goToArea(
    id: String,
    name: String,
    path: List<String>,
  ) = onGoToArea(
    AreaNavKey(
      id = id,
      name = name,
      path = path,
    ),
  )

  fun goToClimb(
    id: String,
    name: String,
    path: List<String>,
  ) = onGoToClimb(
    ClimbScreen(
      id = id,
      name = name,
      path = path,
    ),
  )

  fun goToGallery(userId: String) = onGoToGallery(userId)

  fun goToLogbook(userId: String) = onGoToLogbook(userId)
}
