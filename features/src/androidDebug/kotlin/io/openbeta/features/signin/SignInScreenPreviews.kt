package io.openbeta.features.signin

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.sign_in_screen_forbidden_error_message
import org.jetbrains.compose.resources.stringResource

@PreviewLightDark
@Composable
private fun SignInScreenPreview() = OpenBetaTheme {
  SignInScreenContent(SignInViewState())
}

@PreviewLightDark
@Composable
private fun SignInScreenWithEmailAndPasswordPreview() = OpenBetaTheme {
  SignInScreenContent(
    SignInViewState(
      email = "123@gmail.com",
      password = "password",
      signInButtonEnabled = true,
    ),
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenWithVisiblePasswordPreview() = OpenBetaTheme {
  SignInScreenContent(
    SignInViewState(
      email = "123@gmail.com",
      password = "password",
      showPassword = true,
      signInButtonEnabled = true,
    ),
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenSigningInPreview() = OpenBetaTheme {
  SignInScreenContent(
    SignInViewState(
      email = "123@gmail.com",
      password = "password",
      showPassword = true,
      signInButtonEnabled = false,
      loading = true,
    ),
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenErrorPreview() = OpenBetaTheme {
  SignInScreenContent(
    SignInViewState(
      email = "123@gmail.com",
      password = "password",
      showPassword = true,
      signInButtonEnabled = true,
      loading = true,
      error = stringResource(Res.string.sign_in_screen_forbidden_error_message),
    ),
  )
}
