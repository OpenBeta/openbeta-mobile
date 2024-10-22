package io.openbeta.features.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun SearchScreenNavDrawerPreview() = OpenBetaTheme {
  SearchScreenNavDrawer(actionHandler = object : SearchScreenActionHandler { })
}
