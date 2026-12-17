package io.openbeta.features.navdrawer

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface NavDrawerUiAction : UiAction {
  data object LogBookClick : NavDrawerUiAction

  data object BookmarksClick : NavDrawerUiAction

  data object DownloadsClick : NavDrawerUiAction

  data object ForumsClick : NavDrawerUiAction

  data object SettingsClick : NavDrawerUiAction

  data object AboutClick : NavDrawerUiAction

  data object SignInClick : NavDrawerUiAction

  data object ProfileClick : NavDrawerUiAction

  data object RateAppClick : NavDrawerUiAction

  data object FeedbackClick : NavDrawerUiAction

  data object VersionClick : NavDrawerUiAction

  data object FeatureFlagsClick : NavDrawerUiAction
}
