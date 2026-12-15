package io.openbeta.features.settings

import io.openbeta.data.settings.Theme
import io.openbeta.ui.common.uimodel.UiState

internal data class SettingsUiState(
  val theme: Theme,
  val dynamicColorSchemeEnabled: Boolean,
  val onAction: (SettingsUiAction) -> Unit,
) : UiState
