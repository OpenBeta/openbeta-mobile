package io.openbeta.features.climbfilter

import io.openbeta.data.climbfilter.ClimbFilter
import io.openbeta.ui.common.uimodel.UiState

internal data class ClimbFilterUiState(
  val climbFilter: ClimbFilter,
  val isBoulderingArea: Boolean,
  val onAction: (ClimbFilterUiAction) -> Unit,
) : UiState
