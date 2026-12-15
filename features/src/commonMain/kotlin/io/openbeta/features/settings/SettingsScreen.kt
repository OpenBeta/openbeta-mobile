package io.openbeta.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.settings.Theme
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.settings.SettingsUiAction.BackClick
import io.openbeta.features.settings.SettingsUiAction.DynamicColorSchemeCheckChange
import io.openbeta.features.settings.SettingsUiAction.ThemeSelected
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.platform.Platform
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.settings_screen_appearance_header
import openbeta.features.generated.resources.settings_screen_color_header
import openbeta.features.generated.resources.settings_screen_dynamic_color_scheme_label
import openbeta.features.generated.resources.settings_screen_theme_dark_label
import openbeta.features.generated.resources.settings_screen_theme_light_label
import openbeta.features.generated.resources.settings_screen_theme_system_label
import openbeta.features.generated.resources.settings_screen_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Serializable
data object SettingsScreen : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<SettingsViewModel>()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    SettingsScreenContent(
      viewState = viewState,
      onUiAction = viewModel::onUiAction,
    )
  }
}

@Composable
internal fun SettingsScreenContent(
  viewState: SettingsViewState,
  onUiAction: (SettingsUiAction) -> Unit,
) = Scaffold(
  topBar = { TopAppBar(onUiAction = onUiAction) },
) { paddingValues ->
  Column(
    modifier = Modifier.padding(paddingValues)
      .padding(16.dp),
  ) {
    AppearanceHeader()

    ThemeOptions(
      viewState = viewState,
      onUiAction = onUiAction,
    )

    ColorHeader(modifier = Modifier.padding(top = 16.dp))

    if (Platform.dynamicColorSchemeSupported) {
      DynamicColorSchemeOption(
        modifier = Modifier.fillMaxWidth(),
        viewState = viewState,
        onUiAction = onUiAction,
      )
    }
  }
}

@Composable
private fun TopAppBar(onUiAction: (SettingsUiAction) -> Unit) = TopAppBar(
  title = { Text(stringResource(Res.string.settings_screen_title)) },
  navigationIcon = { BackButton(onUiAction = onUiAction) },
)

@Composable
private fun BackButton(onUiAction: (SettingsUiAction) -> Unit) {
  IconButton(
    onClick = { onUiAction(BackClick) },
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowBack,
      contentDescription = null,
    )
  }
}

@Composable
private fun AppearanceHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.settings_screen_appearance_header),
  style = MaterialTheme.typography.titleSmall,
  color = MaterialTheme.colorScheme.primary,
)

@Composable
private fun ThemeOptions(
  viewState: SettingsViewState,
  onUiAction: (SettingsUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Column(modifier = modifier) {
  LightThemeRadioButton(viewState = viewState, onUiAction = onUiAction)
  DarkThemeRadioButton(viewState = viewState, onUiAction = onUiAction)
  SystemThemeRadioButton(viewState = viewState, onUiAction = onUiAction)
}

@Composable
private fun LightThemeRadioButton(
  viewState: SettingsViewState,
  onUiAction: (SettingsUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = spacedBy(16.dp),
) {
  RadioButton(
    selected = viewState.theme == Theme.Light,
    onClick = { onUiAction(ThemeSelected(Theme.Light)) },
  )
  Text(
    text = stringResource(Res.string.settings_screen_theme_light_label),
    style = MaterialTheme.typography.bodyLarge,
  )
}

@Composable
private fun DarkThemeRadioButton(
  viewState: SettingsViewState,
  onUiAction: (SettingsUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = spacedBy(16.dp),
) {
  RadioButton(
    selected = viewState.theme == Theme.Dark,
    onClick = { onUiAction(ThemeSelected(Theme.Dark)) },
  )
  Text(
    text = stringResource(Res.string.settings_screen_theme_dark_label),
    style = MaterialTheme.typography.bodyLarge,
  )
}

@Composable
private fun SystemThemeRadioButton(
  viewState: SettingsViewState,
  onUiAction: (SettingsUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = spacedBy(16.dp),
) {
  RadioButton(
    selected = viewState.theme == Theme.System,
    onClick = { onUiAction(ThemeSelected(Theme.System)) },
  )
  Text(
    text = stringResource(Res.string.settings_screen_theme_system_label),
    style = MaterialTheme.typography.bodyLarge,
  )
}

@Composable
private fun ColorHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.settings_screen_color_header),
  style = MaterialTheme.typography.titleSmall,
  color = MaterialTheme.colorScheme.primary,
)

@Composable
private fun DynamicColorSchemeOption(
  viewState: SettingsViewState,
  onUiAction: (SettingsUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = Arrangement.SpaceBetween,
) {
  Text(
    text = stringResource(Res.string.settings_screen_dynamic_color_scheme_label),
    style = MaterialTheme.typography.bodyLarge,
  )
  Switch(
    checked = viewState.dynamicColorSchemeEnabled,
    onCheckedChange = { onUiAction(DynamicColorSchemeCheckChange(it)) },
  )
}

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() = OpenBetaTheme {
  SettingsScreenContent(viewState = SettingsViewState(), onUiAction = {})
}
