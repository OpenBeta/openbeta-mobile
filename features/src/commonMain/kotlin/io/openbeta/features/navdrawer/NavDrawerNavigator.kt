package io.openbeta.features.navdrawer

@Suppress("detekt:LongParameterList")
internal class NavDrawerNavigator(
  private val onGoToLogbook: (String) -> Unit,
  private val onGoToProfile: (String) -> Unit,
  private val onGoToBookmarks: () -> Unit,
  private val onGoToDownloads: () -> Unit,
  private val onGoToSettings: () -> Unit,
  private val onGoToSignIn: () -> Unit,
  private val onGoToAbout: () -> Unit,
  private val onGoToFeatureFlags: () -> Unit,
) {
  fun goToLogbook(userId: String) = onGoToLogbook(userId)

  fun goToProfile(userId: String) = onGoToProfile(userId)

  fun goToBookmarks() = onGoToBookmarks()

  fun goToDownloads() = onGoToDownloads()

  fun goToSettings() = onGoToSettings()

  fun goToSignIn() = onGoToSignIn()

  fun goToAbout() = onGoToAbout()

  fun goToFeatureFlags() = onGoToFeatureFlags()
}
