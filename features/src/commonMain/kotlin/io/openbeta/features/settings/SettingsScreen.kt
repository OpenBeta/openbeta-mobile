package io.openbeta.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.openbeta.data.settings.LengthUnit
import io.openbeta.data.settings.Theme
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.settings.SettingsUiAction.AreaOutlineCheckChange
import io.openbeta.features.settings.SettingsUiAction.BackClick
import io.openbeta.features.settings.SettingsUiAction.DynamicColorSchemeCheckChange
import io.openbeta.features.settings.SettingsUiAction.LengthUnitSelected
import io.openbeta.features.settings.SettingsUiAction.ThemeSelected
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.platform.Platform
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.settings_screen_appearance_header
import openbeta.features.generated.resources.settings_screen_color_header
import openbeta.features.generated.resources.settings_screen_dynamic_color_scheme_label
import openbeta.features.generated.resources.settings_screen_map_header
import openbeta.features.generated.resources.settings_screen_outline_selected_area_label
import openbeta.features.generated.resources.settings_screen_theme_dark_label
import openbeta.features.generated.resources.settings_screen_theme_light_label
import openbeta.features.generated.resources.settings_screen_theme_system_label
import openbeta.features.generated.resources.settings_screen_title
import openbeta.features.generated.resources.settings_screen_units_header
import openbeta.features.generated.resources.settings_screen_units_imperial_label
import openbeta.features.generated.resources.settings_screen_units_metric_label
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsScreen(uiState: SettingsUiState) = Scaffold(
  topBar = { TopAppBar(onBackClick = { uiState.onAction(BackClick) }) },
) { paddingValues ->
  Column(
    modifier = Modifier.verticalScroll(rememberScrollState())
      .padding(paddingValues)
      .padding(16.dp),
  ) {
    AppearanceHeader()

    ThemeOptions(uiState = uiState)

    ColorHeader(modifier = Modifier.padding(top = 16.dp))

    if (Platform.dynamicColorSchemeSupported) {
      DynamicColorSchemeOption(
        modifier = Modifier.fillMaxWidth(),
        uiState = uiState,
      )
    }

    UnitsHeader(modifier = Modifier.padding(top = 16.dp))

    LengthUnitOptions(uiState = uiState)

    MapHeader(modifier = Modifier.padding(top = 16.dp))

    AreaOutlineOption(
      modifier = Modifier.fillMaxWidth(),
      uiState = uiState,
    )
  }
}

@Composable
private fun TopAppBar(onBackClick: () -> Unit) = TopAppBar(
  title = { Text(stringResource(Res.string.settings_screen_title)) },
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
private fun AppearanceHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.settings_screen_appearance_header),
  style = MaterialTheme.typography.titleSmall,
  color = MaterialTheme.colorScheme.primary,
)

@Composable
private fun ThemeOptions(
  uiState: SettingsUiState,
  modifier: Modifier = Modifier,
) = Column(modifier = modifier) {
  LightThemeRadioButton(uiState = uiState)
  DarkThemeRadioButton(uiState = uiState)
  SystemThemeRadioButton(uiState = uiState)
}

@Composable
private fun LightThemeRadioButton(
  uiState: SettingsUiState,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = spacedBy(16.dp),
) {
  RadioButton(
    selected = uiState.theme == Theme.Light,
    onClick = { uiState.onAction(ThemeSelected(Theme.Light)) },
  )
  Text(
    text = stringResource(Res.string.settings_screen_theme_light_label),
    style = MaterialTheme.typography.bodyLarge,
  )
}

@Composable
private fun DarkThemeRadioButton(
  uiState: SettingsUiState,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = spacedBy(16.dp),
) {
  RadioButton(
    selected = uiState.theme == Theme.Dark,
    onClick = { uiState.onAction(ThemeSelected(Theme.Dark)) },
  )
  Text(
    text = stringResource(Res.string.settings_screen_theme_dark_label),
    style = MaterialTheme.typography.bodyLarge,
  )
}

@Composable
private fun SystemThemeRadioButton(
  uiState: SettingsUiState,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = spacedBy(16.dp),
) {
  RadioButton(
    selected = uiState.theme == Theme.System,
    onClick = { uiState.onAction(ThemeSelected(Theme.System)) },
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
  uiState: SettingsUiState,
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
    checked = uiState.dynamicColorSchemeEnabled,
    onCheckedChange = { uiState.onAction(DynamicColorSchemeCheckChange(it)) },
  )
}

@Composable
private fun UnitsHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.settings_screen_units_header),
  style = MaterialTheme.typography.titleSmall,
  color = MaterialTheme.colorScheme.primary,
)

@Composable
private fun LengthUnitOptions(
  uiState: SettingsUiState,
  modifier: Modifier = Modifier,
) = Column(modifier = modifier) {
  MetricRadioButton(uiState = uiState)
  ImperialRadioButton(uiState = uiState)
}

@Composable
private fun MetricRadioButton(
  uiState: SettingsUiState,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = spacedBy(16.dp),
) {
  RadioButton(
    selected = uiState.lengthUnit == LengthUnit.Metric,
    onClick = { uiState.onAction(LengthUnitSelected(LengthUnit.Metric)) },
  )
  Text(
    text = stringResource(Res.string.settings_screen_units_metric_label),
    style = MaterialTheme.typography.bodyLarge,
  )
}

@Composable
private fun ImperialRadioButton(
  uiState: SettingsUiState,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = spacedBy(16.dp),
) {
  RadioButton(
    selected = uiState.lengthUnit == LengthUnit.Imperial,
    onClick = { uiState.onAction(LengthUnitSelected(LengthUnit.Imperial)) },
  )
  Text(
    text = stringResource(Res.string.settings_screen_units_imperial_label),
    style = MaterialTheme.typography.bodyLarge,
  )
}

@Composable
private fun MapHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.settings_screen_map_header),
  style = MaterialTheme.typography.titleSmall,
  color = MaterialTheme.colorScheme.primary,
)

@Composable
private fun AreaOutlineOption(
  uiState: SettingsUiState,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = Arrangement.SpaceBetween,
) {
  Text(
    text = stringResource(Res.string.settings_screen_outline_selected_area_label),
    style = MaterialTheme.typography.bodyLarge,
  )
  Switch(
    checked = uiState.areaOutlineEnabled,
    onCheckedChange = { uiState.onAction(AreaOutlineCheckChange(it)) },
  )
}

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() = OpenBetaTheme {
  SettingsScreen(
    uiState = SettingsUiState(
      theme = Theme.Light,
      dynamicColorSchemeEnabled = false,
      lengthUnit = LengthUnit.Metric,
      areaOutlineEnabled = true,
      onAction = {},
    ),
  )
}
