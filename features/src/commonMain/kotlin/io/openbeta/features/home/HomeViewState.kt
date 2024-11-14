package io.openbeta.features.home

import androidx.compose.runtime.Immutable
import io.openbeta.data.search.AreaSearchResult
import io.openbeta.data.search.ClimbSearchResult
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal sealed interface HomeViewState {

  @Immutable
  data object Loading : HomeViewState

  @Immutable
  data class ShowingHistory(
    val searchHistory: ImmutableList<String> = persistentListOf(),
  ) : HomeViewState

  @Immutable
  data class ShowingResults(
    val areaSearchResults: ImmutableList<AreaSearchResult> = persistentListOf(),
    val climbSearchResults: ImmutableList<ClimbSearchResult> = persistentListOf(),
    val areaFilterSelected: Boolean = true,
    val climbFilterSelected: Boolean = true,
  ) : HomeViewState {
    val allFiltersSelected = areaFilterSelected && climbFilterSelected

    val noFiltersSelected = !areaFilterSelected && !climbFilterSelected

    val hasNoResults = areaSearchResults.isEmpty() && climbSearchResults.isEmpty()

    val allResultsFiltered = noFiltersSelected ||
      (!climbFilterSelected && areaSearchResults.isEmpty()) ||
      (!areaFilterSelected && climbSearchResults.isEmpty())
  }

  @Immutable
  data object NetworkError : HomeViewState

  @Immutable
  data object UnknownError : HomeViewState
}
