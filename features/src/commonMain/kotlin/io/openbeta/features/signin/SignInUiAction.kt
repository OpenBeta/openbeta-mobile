package io.openbeta.features.signin

internal sealed interface SignInUiAction {
  data object BackClick : SignInUiAction

  data object PasswordVisibilityClick : SignInUiAction

  data object SignInClick : SignInUiAction

  data object CreateAccountClick : SignInUiAction
}
