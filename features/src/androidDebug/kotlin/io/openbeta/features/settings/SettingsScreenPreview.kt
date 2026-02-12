package io.openbeta.features.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() = OpenBetaTheme {
  SettingsScreenContent(viewState = SettingsViewState(), onUiAction = {})
}
