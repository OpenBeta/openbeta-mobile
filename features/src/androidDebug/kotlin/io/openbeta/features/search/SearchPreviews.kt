package io.openbeta.features.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.data.search.AreaSearchResult
import io.openbeta.data.search.ClimbSearchResult
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.collections.immutable.persistentListOf

@PreviewLightDark
@Composable
private fun InactivePreview() = OpenBetaTheme {
  SearchScreenContent(
    viewState = SearchViewState.ShowingHistory(),
    mapViewState = MapViewState(),
    onSearchQueryChange = { },
    onSearchExpandedChange = { },
    onBackClick = { },
    onClearClick = { },
    onSearch = { },
    onAreaFilterClick = { },
    onClimbFilterClick = { },
    onAreaSearchResultClick = { },
    onClimbSearchResultClick = { },
    onSearchHistoryEntryClick = { },
    onRetryClick = { },
  )
}

@PreviewLightDark
@Composable
private fun NoResultsPreview() = OpenBetaTheme {
  SearchScreenContent(
    viewState = SearchViewState.ShowingResults(
      searchExpanded = true,
      searchQuery = "Atlantis",
    ),
    mapViewState = MapViewState(),
    onSearchQueryChange = { },
    onSearchExpandedChange = { },
    onBackClick = { },
    onClearClick = { },
    onSearch = { },
    onAreaFilterClick = { },
    onClimbFilterClick = { },
    onAreaSearchResultClick = { },
    onClimbSearchResultClick = { },
    onSearchHistoryEntryClick = { },
    onRetryClick = { },
  )
}

@PreviewLightDark
@Composable
private fun ShowingSearchResultsPreview() = OpenBetaTheme {
  SearchScreenContent(
    viewState = SearchViewState.ShowingResults(
      searchExpanded = true,
      searchQuery = "Atlantis",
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
    onSearchQueryChange = { },
    onSearchExpandedChange = { },
    onBackClick = { },
    onClearClick = { },
    onSearch = { },
    onAreaFilterClick = { },
    onClimbFilterClick = { },
    onAreaSearchResultClick = { },
    onClimbSearchResultClick = { },
    onSearchHistoryEntryClick = { },
    onRetryClick = { },
  )
}

@PreviewLightDark
@Composable
private fun ShowingHistoryPreview() = OpenBetaTheme {
  SearchScreenContent(
    viewState = SearchViewState.ShowingHistory(
      searchExpanded = true,
      searchQuery = "",
      searchHistory = persistentListOf(
        "Atlantis",
        "The Pond",
        "Yosemite",
      ),
    ),
    mapViewState = MapViewState(),
    onSearchQueryChange = { },
    onSearchExpandedChange = { },
    onBackClick = { },
    onClearClick = { },
    onSearch = { },
    onAreaFilterClick = { },
    onClimbFilterClick = { },
    onAreaSearchResultClick = { },
    onClimbSearchResultClick = { },
    onSearchHistoryEntryClick = { },
    onRetryClick = { },
  )
}

@PreviewLightDark
@Composable
private fun NetworkErrorPreview() = OpenBetaTheme {
  SearchScreenContent(
    viewState = SearchViewState.NetworkError(
      searchExpanded = true,
      searchQuery = "",
    ),
    mapViewState = MapViewState(),
    onSearchQueryChange = { },
    onSearchExpandedChange = { },
    onBackClick = { },
    onClearClick = { },
    onSearch = { },
    onAreaFilterClick = { },
    onClimbFilterClick = { },
    onAreaSearchResultClick = { },
    onClimbSearchResultClick = { },
    onSearchHistoryEntryClick = { },
    onRetryClick = { },
  )
}

@PreviewLightDark
@Composable
private fun UnknownErrorPreview() = OpenBetaTheme {
  SearchScreenContent(
    viewState = SearchViewState.UnknownError(
      searchExpanded = true,
      searchQuery = "",
    ),
    mapViewState = MapViewState(),
    onSearchQueryChange = { },
    onSearchExpandedChange = { },
    onBackClick = { },
    onClearClick = { },
    onSearch = { },
    onAreaFilterClick = { },
    onClimbFilterClick = { },
    onAreaSearchResultClick = { },
    onClimbSearchResultClick = { },
    onSearchHistoryEntryClick = { },
    onRetryClick = { },
  )
}
