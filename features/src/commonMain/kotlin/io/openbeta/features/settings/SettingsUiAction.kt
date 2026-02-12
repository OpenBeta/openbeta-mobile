package io.openbeta.features.settings

import io.openbeta.data.settings.Theme

internal sealed interface SettingsUiAction {
  data object BackClick : SettingsUiAction

  data class ThemeSelected(val theme: Theme) : SettingsUiAction

  data class DynamicColorSchemeCheckChange(val enabled: Boolean) : SettingsUiAction
}
