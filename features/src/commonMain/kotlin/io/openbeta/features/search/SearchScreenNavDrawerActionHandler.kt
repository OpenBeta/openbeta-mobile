package io.openbeta.features.search

internal interface SearchScreenNavDrawerActionHandler {

  fun onBookmarksClick() = Unit

  fun onSettingsClicked() = Unit

  fun onSignInClicked() = Unit

  fun onProfileClick() = Unit
}
