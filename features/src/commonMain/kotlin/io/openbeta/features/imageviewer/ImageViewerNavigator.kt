package io.openbeta.features.imageviewer

import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.profile.ProfileNavKey

internal class ImageViewerNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToArea: (AreaNavKey) -> Unit,
  private val onGoToClimb: (ClimbNavKey) -> Unit,
  private val onGoToProfile: (ProfileNavKey) -> Unit,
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
  ) = onGoToClimb(
    ClimbNavKey(
      id = id,
      name = name,
      path = path,
    ),
  )

  fun goToProfile(
    userId: String,
    username: String,
  ) = onGoToProfile(
    ProfileNavKey(
      userId = userId,
      username = username,
    ),
  )
}
