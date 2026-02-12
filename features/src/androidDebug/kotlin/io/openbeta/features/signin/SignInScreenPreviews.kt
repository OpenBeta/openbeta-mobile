package io.openbeta.features.signin

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.sign_in_screen_forbidden_error_message
import org.jetbrains.compose.resources.stringResource

@PreviewLightDark
@Composable
private fun SignInScreenPreview() = OpenBetaTheme {
  val emailState = TextFieldState()
  val passwordState = TextFieldState()
  SignInScreenContent(
    emailState = emailState,
    passwordState = passwordState,
    viewState = SignInViewState(),
    onUiAction = {},
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenWithEmailAndPasswordPreview() = OpenBetaTheme {
  SignInScreenContent(
    emailState = TextFieldState("123@gmail.com"),
    passwordState = TextFieldState("password"),
    viewState = SignInViewState(
      signInButtonEnabled = true,
    ),
    onUiAction = {},
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenWithVisiblePasswordPreview() = OpenBetaTheme {
  SignInScreenContent(
    emailState = TextFieldState("123@gmail.com"),
    passwordState = TextFieldState("password"),
    viewState = SignInViewState(
      showPassword = true,
      signInButtonEnabled = true,
    ),
    onUiAction = {},
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenSigningInPreview() = OpenBetaTheme {
  SignInScreenContent(
    emailState = TextFieldState("123@gmail.com"),
    passwordState = TextFieldState("password"),
    viewState = SignInViewState(
      showPassword = true,
      signInButtonEnabled = false,
      loading = true,
    ),
    onUiAction = {},
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenErrorPreview() = OpenBetaTheme {
  SignInScreenContent(
    emailState = TextFieldState("123@gmail.com"),
    passwordState = TextFieldState("password"),
    viewState = SignInViewState(
      showPassword = true,
      signInButtonEnabled = true,
      loading = false,
      error = stringResource(Res.string.sign_in_screen_forbidden_error_message),
    ),
    onUiAction = {},
  )
}
