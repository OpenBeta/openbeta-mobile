package io.openbeta.features.home

import io.openbeta.data.map.CragMapArea
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface HomeUiAction : UiAction {
  data object SatelliteButtonClick : HomeUiAction

  data object CompassClick : HomeUiAction

  data object UserLocationClick : HomeUiAction

  data class BottomSheetAreaClick(val area: CragMapArea) : HomeUiAction
}
