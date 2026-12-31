package io.openbeta.features.settings

import io.openbeta.data.settings.LengthUnit
import io.openbeta.data.settings.Theme
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface SettingsUiAction : UiAction {
  data object BackClick : SettingsUiAction

  data class ThemeSelected(val theme: Theme) : SettingsUiAction

  data class DynamicColorSchemeCheckChange(val enabled: Boolean) : SettingsUiAction

  data class LengthUnitSelected(val lengthUnit: LengthUnit) : SettingsUiAction

  data class AreaOutlineCheckChange(val enabled: Boolean) : SettingsUiAction
}
