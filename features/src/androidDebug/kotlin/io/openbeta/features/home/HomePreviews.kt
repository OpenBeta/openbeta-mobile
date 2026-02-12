package io.openbeta.features.home

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.data.search.AreaSearchResult
import io.openbeta.data.search.ClimbSearchResult
import io.openbeta.features.navdrawer.NavDrawerViewState
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun InactivePreview() = OpenBetaTheme {
  HomeScreenContent(
    navDrawerState = rememberDrawerState(
      initialValue = DrawerValue.Closed,
    ),
    bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    searchExpanded = false,
    loading = false,
    searchQuery = TextFieldState(),
    viewState = HomeViewState.ShowingHistory(),
    mapViewState = MapViewState(),
    navDrawerViewState = NavDrawerViewState(),
    onHomeUiAction = {},
    onNavDrawerUiAction = {},
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun NoResultsPreview() = OpenBetaTheme {
  HomeScreenContent(
    navDrawerState = rememberDrawerState(
      initialValue = DrawerValue.Closed,
    ),
    bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    searchExpanded = true,
    loading = false,
    searchQuery = TextFieldState("Atlantis"),
    viewState = HomeViewState.ShowingResults(),
    mapViewState = MapViewState(),
    navDrawerViewState = NavDrawerViewState(),
    onHomeUiAction = {},
    onNavDrawerUiAction = {},
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun ShowingSearchResultsPreview() = OpenBetaTheme {
  HomeScreenContent(
    navDrawerState = rememberDrawerState(
      initialValue = DrawerValue.Closed,
    ),
    bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    searchExpanded = true,
    loading = false,
    searchQuery = TextFieldState("Atlantis"),
    viewState = HomeViewState.ShowingResults(
      climbSearchResults = persistentListOf(
        ClimbSearchResult(
          id = "c1",
          name = "Atlantis",
          path = persistentListOf("USA", "Utah", "Southwest Utah", "Saint George", "Black Rocks", "Shady Side"),
          grade = "5.10b",
          type = "sport",
        ),
      ),
      areaSearchResults = persistentListOf(
        AreaSearchResult(
          id = "a1",
          name = "Atlantis",
          pathTokens = persistentListOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis"),
          totalClimbs = 50,
        ),
        AreaSearchResult(
          id = "a2",
          name = "Atlantis Area",
          pathTokens = persistentListOf(
            "USA",
            "California",
            "Joshua Tree National Park",
            "Lost Horse Area",
            "Atlantis Area",
          ),
          totalClimbs = 50,
        ),
      ),
    ),
    mapViewState = MapViewState(),
    navDrawerViewState = NavDrawerViewState(),
    onHomeUiAction = {},
    onNavDrawerUiAction = {},
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun ShowingHistoryPreview() = OpenBetaTheme {
  HomeScreenContent(
    navDrawerState = rememberDrawerState(
      initialValue = DrawerValue.Closed,
    ),
    bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    searchExpanded = true,
    loading = false,
    searchQuery = TextFieldState(),
    viewState = HomeViewState.ShowingHistory(
      searchHistory = persistentListOf(
        "Atlantis",
        "The Pond",
        "Yosemite",
      ),
    ),
    mapViewState = MapViewState(),
    navDrawerViewState = NavDrawerViewState(),
    onHomeUiAction = {},
    onNavDrawerUiAction = {},
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun ShowingBottomSheetPreview() = OpenBetaTheme {
  HomeScreenContent(
    navDrawerState = rememberDrawerState(
      initialValue = DrawerValue.Closed,
    ),
    bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
      bottomSheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.Expanded,
      ),
    ),
    searchExpanded = false,
    loading = false,
    searchQuery = TextFieldState(),
    viewState = HomeViewState.ShowingHistory(),
    mapViewState = MapViewState(
      selectedArea = fakeCragMapAreas.first(),
    ),
    navDrawerViewState = NavDrawerViewState(),
    onHomeUiAction = {},
    onNavDrawerUiAction = {},
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun NetworkErrorPreview() = OpenBetaTheme {
  HomeScreenContent(
    navDrawerState = rememberDrawerState(
      initialValue = DrawerValue.Closed,
    ),
    bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    searchExpanded = true,
    loading = false,
    searchQuery = TextFieldState(),
    viewState = HomeViewState.NetworkError,
    mapViewState = MapViewState(),
    navDrawerViewState = NavDrawerViewState(),
    onHomeUiAction = {},
    onNavDrawerUiAction = {},
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun UnknownErrorPreview() = OpenBetaTheme {
  HomeScreenContent(
    navDrawerState = rememberDrawerState(
      initialValue = DrawerValue.Closed,
    ),
    bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    searchExpanded = true,
    loading = false,
    searchQuery = TextFieldState(),
    viewState = HomeViewState.UnknownError,
    mapViewState = MapViewState(),
    navDrawerViewState = NavDrawerViewState(),
    onHomeUiAction = {},
    onNavDrawerUiAction = {},
  )
}
