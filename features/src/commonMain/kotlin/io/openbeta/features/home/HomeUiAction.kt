package io.openbeta.features.home

import io.openbeta.data.map.CragMapArea
import io.openbeta.features.navdrawer.NavDrawerUiAction
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface HomeUiAction : UiAction {
  data object BackClick : HomeUiAction

  data object ClearClick : HomeUiAction

  data class Search(val query: String) : HomeUiAction

  data object AreaFilterClick : HomeUiAction

  data object ClimbFilterClick : HomeUiAction

  data class AreaSearchResultClick(val id: String) : HomeUiAction

  data class ClimbSearchResultClick(val id: String) : HomeUiAction

  data class SearchHistoryEntryClick(val entry: String) : HomeUiAction

  data object RetryClick : HomeUiAction

  data object SatelliteButtonClick : HomeUiAction

  data object CompassClick : HomeUiAction

  data object UserLocationClick : HomeUiAction

  data class BottomSheetAreaClick(val area: CragMapArea) : HomeUiAction

  data class NavDrawerClick(val action: NavDrawerUiAction) : HomeUiAction
}
