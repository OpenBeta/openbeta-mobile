package io.openbeta.features.map

import io.openbeta.data.settings.LengthUnit
import io.openbeta.ui.common.uimodel.UiState

internal data class CragMapUiState(
  val satelliteEnabled: Boolean,
  val lengthUnit: LengthUnit,
  val displayCurrentLocation: Boolean,
  val onAction: (CragMapUiAction) -> Unit,
) : UiState
