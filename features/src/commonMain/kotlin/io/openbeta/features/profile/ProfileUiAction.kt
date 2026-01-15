package io.openbeta.features.profile

internal sealed interface ProfileUiAction {

  data object BackClick : ProfileUiAction

  data object SignOutClick : ProfileUiAction

  data object RetryClick : ProfileUiAction
}
