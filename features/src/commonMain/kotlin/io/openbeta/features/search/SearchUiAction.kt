package io.openbeta.features.search

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface SearchUiAction : UiAction {
  data object BackClick : SearchUiAction

  data object ClearClick : SearchUiAction

  data class Search(val query: String) : SearchUiAction

  data object AreaFilterClick : SearchUiAction

  data object ClimbFilterClick : SearchUiAction

  data class AreaSearchResultClick(val id: String) : SearchUiAction

  data class ClimbSearchResultClick(val id: String) : SearchUiAction

  data class SearchHistoryEntryClick(val entry: String) : SearchUiAction

  data object RetryClick : SearchUiAction
}
