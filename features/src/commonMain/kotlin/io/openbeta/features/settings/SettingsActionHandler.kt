package io.openbeta.features.settings

import io.openbeta.data.settings.Theme

internal interface SettingsActionHandler {

  fun onBackClicked() = Unit

  fun onThemeSelected(theme: Theme) = Unit

  fun onDynamicColorSchemeCheckChange(enabled: Boolean) = Unit
}
