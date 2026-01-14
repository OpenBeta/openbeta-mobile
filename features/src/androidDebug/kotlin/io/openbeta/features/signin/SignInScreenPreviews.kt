package io.openbeta.features.signin

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun SignInScreenPreview() = OpenBetaTheme {
  SignInScreenContent(
    viewState = SignInViewState(),
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenLoadingPreview() = OpenBetaTheme {
  SignInScreenContent(
    viewState = SignInViewState(loading = true),
  )
}
