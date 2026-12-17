package io.openbeta.features.featureflags

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.featureflags.FeatureFlag
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.featureflags.FeatureFlagsUiAction.BackClick
import io.openbeta.features.featureflags.FeatureFlagsUiAction.FeatureFlagCheckChange
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.feature_flags_screen_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FeatureFlagsScreen(uiState: FeatureFlagsUiState) = Scaffold(
  topBar = { TopAppBar(onBackClick = { uiState.onAction(BackClick) }) },
) { paddingValues ->
  LazyColumn(
    modifier = Modifier.padding(paddingValues),
  ) {
    items(
      items = uiState.featureFlags.entries.toList(),
      key = { (featureFlag, _) -> featureFlag.name },
    ) { (featureFlag, enabled) ->
      FeatureFlagItem(
        featureFlag = featureFlag,
        enabled = enabled,
        onCheckChange = { checked ->
          uiState.onAction(
            FeatureFlagCheckChange(
              featureFlag = featureFlag,
              enabled = checked,
            ),
          )
        },
      )
    }
  }
}

@Composable
private fun TopAppBar(onBackClick: () -> Unit) = TopAppBar(
  title = { Text(stringResource(Res.string.feature_flags_screen_title)) },
  navigationIcon = { BackButton(onClick = onBackClick) },
)

@Composable
private fun BackButton(onClick: () -> Unit) {
  IconButton(
    onClick = onClick,
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowBack,
      contentDescription = null,
    )
  }
}

@Composable
private fun FeatureFlagItem(
  featureFlag: FeatureFlag,
  enabled: Boolean,
  onCheckChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) = ListItem(
  modifier = modifier.toggleable(
    value = enabled,
    role = Role.Switch,
    onValueChange = onCheckChange,
  ),
  trailingContent = {
    Switch(
      checked = enabled,
      onCheckedChange = null,
    )
  },
) {
  Text(featureFlag.displayName)
}

@PreviewLightDark
@Composable
private fun FeatureFlagsScreenPreview() = OpenBetaTheme {
  FeatureFlagsScreen(
    uiState = FeatureFlagsUiState(
      featureFlags = mapOf(FeatureFlag.AreaDownload to true),
      onAction = {},
    ),
  )
}
