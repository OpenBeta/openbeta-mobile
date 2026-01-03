package io.openbeta.features.signin

internal data class SignInViewState(
  val error: String = "",
  val showPassword: Boolean = false,
  val signInButtonEnabled: Boolean = false,
  val loading: Boolean = false,
)
