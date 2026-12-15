package io.openbeta.features.home

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Immutable
import io.openbeta.data.search.AreaSearchResult
import io.openbeta.data.search.ClimbSearchResult
import io.openbeta.features.navdrawer.NavDrawerViewState
import io.openbeta.ui.common.uimodel.UiState

internal data class HomeUiState(
  val searchQuery: TextFieldState,
  val loading: Boolean,
  val content: HomeContent,
  val satelliteEnabled: Boolean,
  val displayCurrentLocation: Boolean,
  val navDrawer: NavDrawerViewState,
  val onAction: (HomeUiAction) -> Unit,
) : UiState

@Immutable
internal sealed interface HomeContent {

  @Immutable
  data class ShowingHistory(
    val searchHistory: List<String> = emptyList(),
  ) : HomeContent

  @Immutable
  data class ShowingResults(
    val areaSearchResults: List<AreaSearchResult> = emptyList(),
    val climbSearchResults: List<ClimbSearchResult> = emptyList(),
    val areaFilterSelected: Boolean = true,
    val climbFilterSelected: Boolean = true,
  ) : HomeContent {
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
  data object NetworkError : HomeContent

  @Immutable
  data object UnknownError : HomeContent
}
