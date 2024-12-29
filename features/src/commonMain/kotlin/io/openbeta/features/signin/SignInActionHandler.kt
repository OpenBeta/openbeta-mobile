package io.openbeta.features.signin

internal interface SignInActionHandler {

  fun onBackClick() = Unit

  fun onEmailChange(email: String) = Unit

  fun onPasswordChange(password: String) = Unit

  fun onPasswordVisibilityClick() = Unit

  fun onSignInClick() = Unit

  fun onCreateAccountClick() = Unit
}
