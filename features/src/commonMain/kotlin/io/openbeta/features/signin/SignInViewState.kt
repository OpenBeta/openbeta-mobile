package io.openbeta.features.signin

internal data class SignInViewState(
  val email: String = "",
  val password: String = "",
  val error: String = "",
  val showPassword: Boolean = false,
  val signInButtonEnabled: Boolean = false,
  val loading: Boolean = false,
)
