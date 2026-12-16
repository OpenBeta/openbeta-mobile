package io.openbeta.features.map

import io.openbeta.ui.common.uimodel.UiState

internal data class CragMapUiState(
  val satelliteEnabled: Boolean,
  val displayCurrentLocation: Boolean,
  val onAction: (CragMapUiAction) -> Unit,
) : UiState
