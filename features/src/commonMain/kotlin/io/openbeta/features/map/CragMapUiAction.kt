package io.openbeta.features.map

import io.openbeta.data.map.CragMapArea
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface CragMapUiAction : UiAction {
  data object SatelliteButtonClick : CragMapUiAction

  data object CompassClick : CragMapUiAction

  data object UserLocationClick : CragMapUiAction

  data class BottomSheetAreaClick(val area: CragMapArea) : CragMapUiAction
}
