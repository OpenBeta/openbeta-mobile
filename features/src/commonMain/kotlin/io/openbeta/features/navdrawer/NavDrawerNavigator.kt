package io.openbeta.features.navdrawer

import io.openbeta.data.user.User
import io.openbeta.features.profile.ProfileNavKey

@Suppress("detekt:LongParameterList")
internal class NavDrawerNavigator(
  private val onGoToLogbook: (String) -> Unit,
  private val onGoToProfile: (ProfileNavKey) -> Unit,
  private val onGoToBookmarks: () -> Unit,
  private val onGoToDownloads: () -> Unit,
  private val onGoToSettings: () -> Unit,
  private val onGoToSignIn: () -> Unit,
  private val onGoToAbout: () -> Unit,
  private val onGoToFeatureFlags: () -> Unit,
) {
  fun goToLogbook(userId: String) = onGoToLogbook(userId)

  fun goToProfile(user: User) = onGoToProfile(
    ProfileNavKey(
      userId = user.id,
      name = user.name,
      username = user.username,
      profileImage = user.profileImage,
    ),
  )

  fun goToBookmarks() = onGoToBookmarks()

  fun goToDownloads() = onGoToDownloads()

  fun goToSettings() = onGoToSettings()

  fun goToSignIn() = onGoToSignIn()

  fun goToAbout() = onGoToAbout()

  fun goToFeatureFlags() = onGoToFeatureFlags()
}
