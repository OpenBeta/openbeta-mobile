package io.openbeta.features.imageviewer

import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbScreen

internal class ImageViewerNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToArea: (AreaNavKey) -> Unit,
  private val onGoToClimb: (ClimbScreen) -> Unit,
  private val onGoToProfile: (String) -> Unit,
) {
  fun goBack() = onGoBack()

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
  ) = onGoToClimb(ClimbScreen(id = id, name = name, path = path))

  fun goToProfile(userId: String) = onGoToProfile(userId)
}
