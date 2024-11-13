package io.openbeta.features.home

internal interface NavDrawerActionHandler {

  fun onBookmarksClick() = Unit

  fun onSettingsClicked() = Unit

  fun onSignInClicked() = Unit

  fun onProfileClick() = Unit
}
