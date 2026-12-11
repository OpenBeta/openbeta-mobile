package io.openbeta.features.home

import androidx.compose.runtime.Immutable
import io.openbeta.data.search.AreaSearchResult
import io.openbeta.data.search.ClimbSearchResult

@Immutable
internal sealed interface HomeViewState {

  @Immutable
  data class ShowingHistory(
    val searchHistory: List<String> = emptyList(),
  ) : HomeViewState

  @Immutable
  data class ShowingResults(
    val areaSearchResults: List<AreaSearchResult> = emptyList(),
    val climbSearchResults: List<ClimbSearchResult> = emptyList(),
    val areaFilterSelected: Boolean = true,
    val climbFilterSelected: Boolean = true,
  ) : HomeViewState {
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
  data object NetworkError : HomeViewState

  @Immutable
  data object UnknownError : HomeViewState
}
