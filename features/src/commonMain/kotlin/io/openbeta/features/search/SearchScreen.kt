package io.openbeta.features.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarDefaults.InputField
import androidx.compose.material3.SheetValue.Hidden
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.search.AreaSearchResult
import io.openbeta.data.search.ClimbSearchResult
import io.openbeta.features.common.CragMap
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.navigation.Screen
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.search_screen_area_filter_text
import openbeta.features.generated.resources.search_screen_areas_header
import openbeta.features.generated.resources.search_screen_climb_filter_text
import openbeta.features.generated.resources.search_screen_climbs_header
import openbeta.features.generated.resources.search_screen_no_results_message
import openbeta.features.generated.resources.search_screen_search_placeholder
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Serializable
class SearchScreen : Screen {

  @OptIn(ExperimentalMaterial3Api::class)
  @Composable
  override fun Content() {
    val viewModel = koinViewModel<SearchViewModel>()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val mapViewState by viewModel.mapViewState.collectAsStateWithLifecycle()

    val bottomSheetState = rememberStandardBottomSheetState(
      initialValue = Hidden,
      skipHiddenState = false,
    )
    val bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
      bottomSheetState = bottomSheetState,
    )

    val navDrawerState = rememberDrawerState(
      initialValue = DrawerValue.Closed,
    )

    LaunchedEffect("NavDrawerEvents") {
      viewModel.navDrawerEvents.collect { event ->
        when (event) {
          NavDrawerEvent.Open -> navDrawerState.open()
          NavDrawerEvent.Close -> navDrawerState.close()
        }
      }
    }

    LaunchedEffect("BottomSheetEvents") {
      viewModel.bottomSheetEvents.collect { event ->
        when (event) {
          BottomSheetEvent.Show -> bottomSheetState.expand()
          BottomSheetEvent.Hide -> bottomSheetState.hide()
        }
      }
    }

    SearchScreenContent(
      navDrawerState = navDrawerState,
      bottomSheetScaffoldState = bottomSheetScaffoldState,
      viewState = viewState,
      mapViewState = mapViewState,
      onSearchQueryChange = viewModel::onSearchQueryChange,
      onSearchExpandedChange = viewModel::onSearchExpandedChange,
      onMenuClick = viewModel::onMenuClick,
      onBackClick = viewModel::onBackClick,
      onClearClick = viewModel::onClearClick,
      onSearch = viewModel::onSearch,
      onAreaFilterClick = viewModel::onAreaFilterClick,
      onClimbFilterClick = viewModel::onClimbFilterClick,
      onAreaSearchResultClick = viewModel::onAreaSearchResultClick,
      onClimbSearchResultClick = viewModel::onClimbSearchResultClick,
      onSearchHistoryEntryClick = viewModel::onSearchHistoryEntryClick,
      onRetryClick = viewModel::onRetryClick,
      onCragMapAreaClicked = viewModel::onCragMapAreaClicked,
      onBottomSheetAreaClicked = viewModel::onBottomSheetAreaClicked,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchScreenContent(
  navDrawerState: DrawerState,
  bottomSheetScaffoldState: BottomSheetScaffoldState,
  viewState: SearchViewState,
  mapViewState: MapViewState,
  onSearchQueryChange: (String) -> Unit,
  onSearchExpandedChange: (Boolean) -> Unit,
  onMenuClick: () -> Unit,
  onBackClick: () -> Unit,
  onClearClick: () -> Unit,
  onSearch: (String) -> Unit,
  onAreaFilterClick: () -> Unit,
  onClimbFilterClick: () -> Unit,
  onAreaSearchResultClick: (String) -> Unit,
  onClimbSearchResultClick: (String) -> Unit,
  onSearchHistoryEntryClick: (String) -> Unit,
  onRetryClick: () -> Unit,
  onCragMapAreaClicked: (String) -> Unit,
  onBottomSheetAreaClicked: (String) -> Unit,
) = ModalNavigationDrawer(
  drawerState = navDrawerState,
  drawerContent = { SearchScreenNavDrawer() },
) {
  BottomSheetScaffold(
    scaffoldState = bottomSheetScaffoldState,
    sheetPeekHeight = 0.dp,
    sheetContent = {
      mapViewState.selectedArea?.let {
        CragMapBottomSheet(
          area = it,
          onNameClicked = onBottomSheetAreaClicked,
        )
      }
    },
  ) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      CragMap(
        displayCurrentLocation = mapViewState.displayCurrentLocation,
        modifier = Modifier.fillMaxSize(),
        onAreaClicked = { onCragMapAreaClicked(it) },
      )

      SearchBar(
        modifier = Modifier
          .wrapContentHeight(),
        viewState = viewState,
        onSearchQueryChange = { onSearchQueryChange(it) },
        onExpandedChange = { onSearchExpandedChange(it) },
        onMenuClick = { onMenuClick() },
        onBackClick = { onBackClick() },
        onClearClick = { onClearClick() },
        onSearch = { onSearch(it) },
      ) {
        // Necessary because SearchBar doesn't properly handle dark mode colors for items within it's content layout
        Surface(
          color = SearchBarDefaults.colors().containerColor,
        ) {
          when (viewState) {
            is SearchViewState.Loading -> Loading(
              modifier = Modifier.fillMaxSize(),
            )

            is SearchViewState.ShowingHistory -> SearchHistoryList(
              modifier = Modifier.fillMaxSize(),
              history = viewState.searchHistory,
              onSearchHistoryEntryClick = { onSearchHistoryEntryClick(it) },
            )

            is SearchViewState.ShowingResults -> ShowingResults(
              modifier = Modifier.fillMaxSize(),
              viewState = viewState,
              onAreaFilterClick = { onAreaFilterClick() },
              onClimbFilterClick = { onClimbFilterClick() },
              onAreaSearchResultClick = { onAreaSearchResultClick(it) },
              onClimbSearchResultClick = { onClimbSearchResultClick(it) },
            )

            is SearchViewState.NetworkError -> NetworkError(
              modifier = Modifier.fillMaxSize(),
              onRetryClick = { onRetryClick() },
            )

            is SearchViewState.UnknownError -> UnknownError(
              modifier = Modifier.fillMaxSize(),
              onRetryClick = { onRetryClick() },
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(
  modifier: Modifier = Modifier,
  viewState: SearchViewState,
  onSearchQueryChange: (String) -> Unit,
  onExpandedChange: (Boolean) -> Unit,
  onMenuClick: () -> Unit,
  onBackClick: () -> Unit,
  onClearClick: () -> Unit,
  onSearch: (String) -> Unit,
  content: @Composable ColumnScope.() -> Unit,
) = SearchBar(
  inputField = {
    SearchBarInputField(
      viewState = viewState,
      onSearchQueryChange = { onSearchQueryChange(it) },
      onExpandedChange = { onExpandedChange(it) },
      onSearch = { onSearch(it) },
      onMenuClick = { onMenuClick() },
      onBackClick = { onBackClick() },
      onClearClick = { onClearClick() },
    )
  },
  expanded = viewState.searchExpanded,
  onExpandedChange = { onExpandedChange(it) },
  modifier = modifier,
  content = content,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBarInputField(
  modifier: Modifier = Modifier,
  viewState: SearchViewState,
  onSearchQueryChange: (String) -> Unit,
  onExpandedChange: (Boolean) -> Unit,
  onSearch: (String) -> Unit,
  onMenuClick: () -> Unit,
  onBackClick: () -> Unit,
  onClearClick: () -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current

  InputField(
    modifier = modifier,
    query = viewState.searchQuery,
    onQueryChange = { onSearchQueryChange(it) },
    onSearch = {
      onSearch(it)
      keyboardController?.hide()
    },
    expanded = viewState.searchExpanded,
    onExpandedChange = { onExpandedChange(it) },
    enabled = true,
    placeholder = { SearchPlaceholder() },
    leadingIcon = {
      SearchBarLeadingIcon(
        searchActive = viewState.searchExpanded,
        onBackClick = { onBackClick() },
        onMenuClick = { onMenuClick() },
      )
    },
    trailingIcon = {
      SearchBarTrailingIcon(
        searchActive = viewState.searchExpanded,
        searchQuery = viewState.searchQuery,
        onClick = { onClearClick() },
      )
    },
  )
}

@Composable
private fun SearchPlaceholder() = Text(stringResource(Res.string.search_screen_search_placeholder))

@Composable
private fun SearchBarLeadingIcon(
  searchActive: Boolean,
  onBackClick: () -> Unit,
  onMenuClick: () -> Unit,
) = if (searchActive) {
  Icon(
    modifier = Modifier.clickable { onBackClick() },
    imageVector = Icons.AutoMirrored.Default.ArrowBack,
    contentDescription = null,
  )
} else {
  Icon(
    modifier = Modifier.clickable { onMenuClick() },
    imageVector = Icons.Default.Menu,
    contentDescription = null,
  )
}

@Composable
private fun SearchBarTrailingIcon(
  searchActive: Boolean,
  searchQuery: String,
  onClick: () -> Unit,
) {
  if (searchActive && searchQuery.isNotEmpty()) {
    Icon(
      modifier = Modifier.clickable(
        onClick = { onClick() },
      ),
      imageVector = Icons.Default.Clear,
      contentDescription = null,
    )
  }
}

@Composable
private fun Loading(modifier: Modifier = Modifier) = Box(
  modifier = modifier,
  contentAlignment = Alignment.Center,
) {
  CircularProgressIndicator()
}

@Composable
private fun ShowingResults(
  modifier: Modifier,
  viewState: SearchViewState.ShowingResults,
  onAreaFilterClick: () -> Unit,
  onClimbFilterClick: () -> Unit,
  onAreaSearchResultClick: (String) -> Unit,
  onClimbSearchResultClick: (String) -> Unit,
) = Box {
  if (viewState.hasNoResults || viewState.allResultsFiltered) {
    NoResultsError(
      modifier = Modifier.fillMaxSize(),
    )
  }
  SearchResultsList(
    modifier = modifier,
    viewState = viewState,
    onAreaFilterClick = { onAreaFilterClick() },
    onClimbFilterClick = { onClimbFilterClick() },
    onAreaSearchResultClick = { onAreaSearchResultClick(it) },
    onClimbSearchResultClick = { onClimbSearchResultClick(it) },
  )
}

@Composable
private fun SearchResultsList(
  modifier: Modifier,
  viewState: SearchViewState.ShowingResults,
  onAreaFilterClick: () -> Unit,
  onClimbFilterClick: () -> Unit,
  onAreaSearchResultClick: (String) -> Unit,
  onClimbSearchResultClick: (String) -> Unit,
) = LazyColumn(
  modifier = modifier,
  contentPadding = PaddingValues(bottom = 16.dp),
) {
  item {
    FilterRow(
      areaFilterSelected = viewState.areaFilterSelected,
      climbFilterSelected = viewState.climbFilterSelected,
      onAreaFilterClick = { onAreaFilterClick() },
      onClimbFilterClick = { onClimbFilterClick() },
    )
  }
  if (viewState.climbSearchResults.isNotEmpty() && viewState.allFiltersSelected) {
    item { ClimbSearchResultsHeader() }
  }
  if (viewState.climbFilterSelected) {
    itemsIndexed(viewState.climbSearchResults) { index, searchResult ->
      ClimbSearchResult(
        result = searchResult,
        onClick = { onClimbSearchResultClick(it) },
      )
      if (index < viewState.climbSearchResults.size - 1) {
        HorizontalDivider(
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }
    }
  }
  if (viewState.areaSearchResults.isNotEmpty() && viewState.allFiltersSelected) {
    item { AreaSearchResultsHeader() }
  }
  if (viewState.areaFilterSelected) {
    itemsIndexed(viewState.areaSearchResults) { index, areaSearchResult ->
      AreaSearchResult(
        result = areaSearchResult,
        onClick = { onAreaSearchResultClick(it) },
      )
      if (index < viewState.areaSearchResults.size - 1) {
        HorizontalDivider(
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }
    }
  }
}

@Composable
private fun SearchHistoryList(
  modifier: Modifier,
  history: List<String>,
  onSearchHistoryEntryClick: (String) -> Unit,
) = LazyColumn(
  modifier = modifier,
) {
  items(history) {
    SearchHistoryEntry(
      text = it,
      onClick = { onSearchHistoryEntryClick(it) },
    )
  }
}

@Composable
private fun SearchHistoryEntry(
  modifier: Modifier = Modifier,
  text: String,
  onClick: () -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current

  ListItem(
    modifier = modifier
      .clickable {
        keyboardController?.hide()
        onClick()
      },
    leadingContent = {
      Icon(
        imageVector = Icons.Default.History,
        contentDescription = null,
      )
    },
    headlineContent = { Text(text) },
    colors = ListItemDefaults.colors(
      containerColor = Color.Transparent,
    ),
  )
}

@Composable
private fun FilterRow(
  areaFilterSelected: Boolean,
  climbFilterSelected: Boolean,
  onAreaFilterClick: () -> Unit,
  onClimbFilterClick: () -> Unit,
) = Row(
  modifier = Modifier
    .fillMaxWidth()
    .padding(
      horizontal = 16.dp,
      vertical = 8.dp,
    )
    .wrapContentHeight(),
) {
  FilterChip(
    selected = areaFilterSelected,
    onClick = { onAreaFilterClick() },
    label = { Text(stringResource(Res.string.search_screen_area_filter_text)) },
    leadingIcon = {
      if (areaFilterSelected) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = null,
        )
      }
    },
  )
  Spacer(modifier = Modifier.width(8.dp))
  FilterChip(
    selected = climbFilterSelected,
    onClick = { onClimbFilterClick() },
    label = { Text(stringResource(Res.string.search_screen_climb_filter_text)) },
    leadingIcon = {
      if (climbFilterSelected) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = null,
        )
      }
    },
  )
}

@Composable
private fun AreaSearchResultsHeader() = Text(
  modifier = Modifier.padding(
    top = 8.dp,
    start = 16.dp,
    end = 16.dp,
  ),
  text = stringResource(Res.string.search_screen_areas_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun AreaSearchResult(
  result: AreaSearchResult,
  onClick: (String) -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current

  ListItem(
    modifier = Modifier.clickable {
      keyboardController?.hide()
      onClick(result.id)
    },
    headlineContent = { AreaSearchResultTitle(result) },
    colors = ListItemDefaults.colors(
      containerColor = Color.Transparent,
    ),
  )
}

@Composable
private fun AreaSearchResultTitle(result: AreaSearchResult) {
  val lastPathTokenStartIndex = result.pathText.length - result.pathTokens.last().length
  val spanStyles = listOf(
    AnnotatedString.Range(
      SpanStyle(
        fontWeight = FontWeight.Bold,
      ),
      start = lastPathTokenStartIndex,
      end = result.pathText.length,
    ),
  )

  val titleString = AnnotatedString(
    text = result.pathText,
    spanStyles = spanStyles,
  )

  Text(
    text = titleString,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun ClimbSearchResultsHeader() = Text(
  modifier = Modifier.padding(
    top = 8.dp,
    start = 16.dp,
    end = 16.dp,
  ),
  text = stringResource(Res.string.search_screen_climbs_header),
  style = MaterialTheme.typography.headlineSmall,
)

@Composable
private fun ClimbSearchResult(
  result: ClimbSearchResult,
  onClick: (String) -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current

  ListItem(
    modifier = Modifier.clickable {
      keyboardController?.hide()
      onClick(result.id)
    },
    overlineContent = {
      Text(
        text = result.pathText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    headlineContent = { Text(result.name) },
    supportingContent = { Text(result.subtitle) },
    colors = ListItemDefaults.colors(
      containerColor = Color.Transparent,
    ),
  )
}

@Composable
private fun NoResultsError(modifier: Modifier = Modifier) = ErrorPlaceholder(
  modifier = modifier,
  image = Icons.Rounded.Search,
  message = stringResource(Res.string.search_screen_no_results_message),
)

@Composable
private fun NetworkError(
  modifier: Modifier = Modifier,
  onRetryClick: () -> Unit,
) = ErrorPlaceholder(
  modifier = modifier,
  image = Icons.Rounded.WifiOff,
  message = stringResource(Res.string.common_network_error_message),
  showRetry = true,
  onRetryClick = { onRetryClick() },
)

@Composable
private fun UnknownError(
  modifier: Modifier = Modifier,
  onRetryClick: () -> Unit,
) = ErrorPlaceholder(
  modifier = modifier,
  image = Icons.Rounded.Warning,
  message = stringResource(Res.string.common_generic_error_message),
  showRetry = true,
  onRetryClick = { onRetryClick() },
)
