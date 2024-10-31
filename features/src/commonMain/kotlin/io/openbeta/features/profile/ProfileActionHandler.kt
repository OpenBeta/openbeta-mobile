package io.openbeta.features.profile

internal interface ProfileActionHandler {

  fun onBackClick() = Unit

  fun onSignOutClick() = Unit

  fun onRetryClick() = Unit
}
