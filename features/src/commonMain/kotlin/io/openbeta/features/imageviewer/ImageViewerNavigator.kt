package io.openbeta.features.imageviewer

import io.openbeta.features.area.AreaScreen
import io.openbeta.features.climb.ClimbScreen

internal class ImageViewerNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToArea: (AreaScreen) -> Unit,
  private val onGoToClimb: (ClimbScreen) -> Unit,
  private val onGoToProfile: (String) -> Unit,
) {
  fun goBack() = onGoBack()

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

  fun goToProfile(userId: String) = onGoToProfile(userId)
}
