package io.openbeta.features.home

import kotlinx.serialization.json.JsonObject

internal sealed interface HomeUiAction {
  data object MenuClick : HomeUiAction

  data object BackClick : HomeUiAction

  data object ClearClick : HomeUiAction

  data class SearchExpandedChange(val expanded: Boolean) : HomeUiAction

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

  data class CragMapAreaClick(val json: JsonObject) : HomeUiAction

  data class BottomSheetAreaClick(val id: String) : HomeUiAction
}
