package io.openbeta.features.home

import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey

@Suppress("detekt:LongParameterList")
internal class HomeNavigator(
  private val onGoToArea: (AreaNavKey) -> Unit,
  private val onGoToClimb: (ClimbNavKey) -> Unit,
  private val onGoToLogbook: (String) -> Unit,
  private val onGoToProfile: (String) -> Unit,
  private val onGoToBookmarks: () -> Unit,
  private val onGoToSettings: () -> Unit,
  private val onGoToSignIn: () -> Unit,
  private val onGoToAbout: () -> Unit,
) {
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

  fun goToLogbook(userId: String) = onGoToLogbook(userId)

  fun goToProfile(userId: String) = onGoToProfile(userId)

  fun goToBookmarks() = onGoToBookmarks()

  fun goToSettings() = onGoToSettings()

  fun goToSignIn() = onGoToSignIn()

  fun goToAbout() = onGoToAbout()
}
