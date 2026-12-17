package io.openbeta.features.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SearchBarState
import androidx.compose.runtime.Immutable
import io.openbeta.data.search.AreaSearchResult
import io.openbeta.data.search.ClimbSearchResult
import io.openbeta.ui.common.uimodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
internal data class SearchUiState(
  val searchBarState: SearchBarState,
  val query: TextFieldState,
  val loading: Boolean,
  val showOfflineBanner: Boolean,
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
