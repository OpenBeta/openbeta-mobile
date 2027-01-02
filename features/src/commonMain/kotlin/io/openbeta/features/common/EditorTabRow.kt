package io.openbeta.features.common

import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditorTabRow(
  selectedTab: EditorTab,
  onTabClick: (EditorTab) -> Unit,
  modifier: Modifier = Modifier,
) = PrimaryTabRow(
  modifier = modifier,
  selectedTabIndex = selectedTab.ordinal,
) {
  EditorTab.entries.forEach { tab ->
    Tab(
      selected = tab == selectedTab,
      onClick = { onTabClick(tab) },
      text = { Text(stringResource(tab.label)) },
    )
  }
}

@PreviewLightDark
@Composable
private fun EditorTabRowPreview() = OpenBetaTheme {
  EditorTabRow(
    selectedTab = EditorTab.Edit,
    onTabClick = {},
  )
}
