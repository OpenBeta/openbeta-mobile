package io.openbeta.features.settings

import io.openbeta.data.settings.LengthUnit
import io.openbeta.data.settings.Theme
import io.openbeta.ui.common.uimodel.UiState

internal data class SettingsUiState(
  val theme: Theme,
  val dynamicColorSchemeEnabled: Boolean,
  val lengthUnit: LengthUnit,
  val areaOutlineEnabled: Boolean,
  val onAction: (SettingsUiAction) -> Unit,
) : UiState
