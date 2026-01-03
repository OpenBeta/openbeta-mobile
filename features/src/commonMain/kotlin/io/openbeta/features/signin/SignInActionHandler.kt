package io.openbeta.features.signin

internal interface SignInActionHandler {

  fun onBackClick() = Unit

  fun onPasswordVisibilityClick() = Unit

  fun onSignInClick() = Unit

  fun onCreateAccountClick() = Unit
}
