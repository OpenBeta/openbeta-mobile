package io.openbeta.features.navdrawer

internal interface NavDrawerActionHandler {

  fun onLogBookClick() = Unit

  fun onBookmarksClick() = Unit

  fun onForumsClick() = Unit

  fun onSettingsClicked() = Unit

  fun onSignInClicked() = Unit

  fun onProfileClick() = Unit
}
