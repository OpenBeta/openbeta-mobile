package io.openbeta.features.about

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun AboutScreenPreview() = OpenBetaTheme {
  AboutScreenScaffold(onUiAction = {})
}
