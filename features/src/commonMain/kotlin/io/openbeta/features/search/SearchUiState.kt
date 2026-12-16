package io.openbeta.features.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Immutable
import io.openbeta.data.search.AreaSearchResult
import io.openbeta.data.search.ClimbSearchResult
import io.openbeta.ui.common.uimodel.UiState

internal data class SearchUiState(
  val query: TextFieldState,
  val loading: Boolean,
  val content: SearchContent,
  val onAction: (SearchUiAction) -> Unit,
) : UiState

@Immutable
internal sealed interface SearchContent {

  @Immutable
  data class ShowingHistory(
    val searchHistory: List<String> = emptyList(),
  ) : SearchContent

  @Immutable
  data class ShowingResults(
    val areaSearchResults: List<AreaSearchResult> = emptyList(),
    val climbSearchResults: List<ClimbSearchResult> = emptyList(),
    val areaFilterSelected: Boolean = true,
    val climbFilterSelected: Boolean = true,
  ) : SearchContent {
    val allFiltersSelected = areaFilterSelected && climbFilterSelected

    val noFiltersSelected = !areaFilterSelected && !climbFilterSelected

    val hasNoResults = areaSearchResults.isEmpty() && climbSearchResults.isEmpty()

    val allResultsFiltered = noFiltersSelected ||
      !climbFilterSelected &&
      areaSearchResults.isEmpty() ||
      !areaFilterSelected &&
      climbSearchResults.isEmpty()
  }

  @Immutable
  data object NetworkError : SearchContent

  @Immutable
  data object UnknownError : SearchContent
}
