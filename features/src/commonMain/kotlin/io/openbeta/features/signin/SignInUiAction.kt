package io.openbeta.features.signin

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface SignInUiAction : UiAction {
  data object BackClick : SignInUiAction

  data object PasswordVisibilityClick : SignInUiAction

  data object SignInClick : SignInUiAction

  data object CreateAccountClick : SignInUiAction
}
