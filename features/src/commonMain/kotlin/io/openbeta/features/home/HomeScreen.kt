package io.openbeta.features.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults.InputField
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SheetValue.Hidden
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.search.AreaSearchResult
import io.openbeta.data.search.ClimbSearchResult
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.filled.Check
import io.openbeta.features.common.icons.filled.Clear
import io.openbeta.features.common.icons.filled.History
import io.openbeta.features.common.icons.filled.Landscape
import io.openbeta.features.common.icons.filled.Menu
import io.openbeta.features.common.icons.filled.MyLocation
import io.openbeta.features.common.icons.outlined.Landscape
import io.openbeta.features.common.icons.rounded.Search
import io.openbeta.features.common.icons.rounded.Warning
import io.openbeta.features.common.icons.rounded.WifiOff
import io.openbeta.features.home.HomeUiAction.AreaFilterClick
import io.openbeta.features.home.HomeUiAction.AreaSearchResultClick
import io.openbeta.features.home.HomeUiAction.BackClick
import io.openbeta.features.home.HomeUiAction.BottomSheetAreaClick
import io.openbeta.features.home.HomeUiAction.ClearClick
import io.openbeta.features.home.HomeUiAction.ClimbFilterClick
import io.openbeta.features.home.HomeUiAction.ClimbSearchResultClick
import io.openbeta.features.home.HomeUiAction.CompassClick
import io.openbeta.features.home.HomeUiAction.MenuClick
import io.openbeta.features.home.HomeUiAction.RetryClick
import io.openbeta.features.home.HomeUiAction.SatelliteButtonClick
import io.openbeta.features.home.HomeUiAction.Search
import io.openbeta.features.home.HomeUiAction.SearchHistoryEntryClick
import io.openbeta.features.home.HomeUiAction.UserLocationClick
import io.openbeta.features.map.CragMap
import io.openbeta.features.map.LocalCragMapState
import io.openbeta.features.navdrawer.NavDrawer
import io.openbeta.features.navdrawer.NavDrawerUiAction
import io.openbeta.features.navdrawer.NavDrawerViewState
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.animation.fadeIn
import io.openbeta.ui.common.systembar.SystemBarsController
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.ic_compass
import openbeta.features.generated.resources.search_screen_area_filter_text
import openbeta.features.generated.resources.search_screen_areas_header
import openbeta.features.generated.resources.search_screen_climb_filter_text
import openbeta.features.generated.resources.search_screen_climbs_header
import openbeta.features.generated.resources.search_screen_no_results_message
import openbeta.features.generated.resources.search_screen_search_placeholder
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.min
import kotlin.math.roundToInt

@Serializable
data object HomeScreen : Screen {

  @OptIn(ExperimentalMaterial3Api::class)
  @Composable
  override fun Content() {
    val viewModel = koinViewModel<HomeViewModel>()
    val systemBarsController = koinInject<SystemBarsController>()

    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val mapViewState by viewModel.mapViewState.collectAsStateWithLifecycle()
    val navDrawerViewState by viewModel.navDrawerViewState.collectAsStateWithLifecycle()

    val searchBarState = rememberSearchBarState()
    val bottomSheetState = rememberBottomSheetState(
      initialValue = Hidden,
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

    val lightStatusBars by remember {
      derivedStateOf {
        mapViewState.satelliteEnabled &&
          searchBarState.currentValue != SearchBarValue.Expanded &&
          !navDrawerState.isOpen &&
          !navDrawerState.isAnimationRunning
      }
    }
    LaunchedEffect(lightStatusBars) {
      if (lightStatusBars) {
        systemBarsController.setLightIcons()
      } else {
        systemBarsController.resetIconColor()
      }
    }

    HomeScreenContent(
      navDrawerState = navDrawerState,
      bottomSheetScaffoldState = bottomSheetScaffoldState,
      loading = loading,
      searchQuery = viewModel.searchQuery,
      searchBarState = searchBarState,
      viewState = viewState,
      mapViewState = mapViewState,
      navDrawerViewState = navDrawerViewState,
      onHomeUiAction = viewModel::onHomeUiAction,
      onNavDrawerUiAction = viewModel::onNavDrawerUiAction,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreenContent(
  navDrawerState: DrawerState,
  bottomSheetScaffoldState: BottomSheetScaffoldState,
  loading: Boolean,
  searchBarState: SearchBarState,
  searchQuery: TextFieldState,
  viewState: HomeViewState,
  mapViewState: MapViewState,
  navDrawerViewState: NavDrawerViewState,
  onHomeUiAction: (HomeUiAction) -> Unit,
  onNavDrawerUiAction: (NavDrawerUiAction) -> Unit,
) = ModalNavigationDrawer(
  drawerState = navDrawerState,
  drawerContent = {
    NavDrawer(
      onUiAction = onNavDrawerUiAction,
      viewState = navDrawerViewState,
    )
  },
  gesturesEnabled = navDrawerState.isOpen,
) {
  val cragMapState = LocalCragMapState.current
  val selectedArea by cragMapState.selectedArea

  LaunchedEffect(selectedArea) {
    if (selectedArea == null) {
      bottomSheetScaffoldState.bottomSheetState.hide()
    } else {
      bottomSheetScaffoldState.bottomSheetState.show()
    }
  }

  LaunchedEffect(bottomSheetScaffoldState, cragMapState) {
    snapshotFlow {
      bottomSheetScaffoldState.bottomSheetState.targetValue
    }.collect { value ->
      if (value == Hidden) {
        cragMapState.clearSelection()
      }
    }
  }

  BottomSheetScaffold(
    scaffoldState = bottomSheetScaffoldState,
    sheetPeekHeight = 0.dp,
    sheetContent = {
      selectedArea?.let { area ->
        CragMapBottomSheet(
          modifier = Modifier.animateContentSize(),
          area = area,
          onViewAreaClick = { onHomeUiAction(BottomSheetAreaClick(it)) },
        )
      }
    },
    sheetTonalElevation = 8.dp,
    sheetShadowElevation = 8.dp,
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      CragMap(
        modifier = Modifier.fillMaxSize(),
        satelliteEnabled = mapViewState.satelliteEnabled,
      )

      Column(
        modifier = Modifier
          .wrapContentHeight()
          .align(Alignment.TopCenter),
      ) {
        SearchBar(
          modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 16.dp),
          searchBarState = searchBarState,
          queryState = searchQuery,
          onHomeUiAction = onHomeUiAction,
        ) {
          AnimatedVisibility(loading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          }
          when (viewState) {
            is HomeViewState.ShowingHistory -> SearchHistoryList(
              modifier = Modifier.fillMaxSize(),
              history = viewState.searchHistory,
              onHomeUiAction = onHomeUiAction,
            )

            is HomeViewState.ShowingResults -> ShowingResults(
              modifier = Modifier.fillMaxSize(),
              viewState = viewState,
              onHomeUiAction = onHomeUiAction,
            )

            is HomeViewState.NetworkError -> NetworkError(
              loading = loading,
              onHomeUiAction = onHomeUiAction,
            )

            is HomeViewState.UnknownError -> UnknownError(
              loading = loading,
              onHomeUiAction = onHomeUiAction,
            )
          }
        }

        SatelliteButton(
          modifier = Modifier
            .align(Alignment.End)
            .padding(top = 16.dp),
          enabled = mapViewState.satelliteEnabled,
          onHomeUiAction = onHomeUiAction,
        )

        Compass(
          modifier = Modifier
            .align(Alignment.End)
            .padding(top = 8.dp),
          mapBearing = cragMapState.mapState.cameraPosition.bearing,
          onHomeUiAction = onHomeUiAction,
        )
      }

      AnimatedVisibility(mapViewState.displayCurrentLocation) {
        val bottomSheetState = bottomSheetScaffoldState.bottomSheetState
        val density = LocalDensity.current
        val navBarPadding = WindowInsets.navigationBars.getBottom(density)
        var fabHeight by remember { mutableIntStateOf(0) }

        UserLocationButton(
          modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { fabHeight = it.height }
            .offset {
              IntOffset(
                x = 0,
                y = min(
                  bottomSheetState.requireOffset().roundToInt(),
                  maxHeight.roundToPx() - navBarPadding,
                ) - fabHeight,
              )
            }
            .padding(16.dp),
          onHomeUiAction = onHomeUiAction,
        )
      }
    }
  }
}

@Composable
private fun SearchBar(
  searchBarState: SearchBarState,
  queryState: TextFieldState,
  onHomeUiAction: (HomeUiAction) -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  SearchBar(
    state = searchBarState,
    inputField = {
      SearchBarInputField(
        state = queryState,
        searchBarState = searchBarState,
        onHomeUiAction = onHomeUiAction,
      )
    },
    modifier = modifier,
  )

  if (searchBarState.currentValue == SearchBarValue.Expanded) {
    ExpandedFullScreenSearchBar(
      state = searchBarState,
      inputField = {
        SearchBarInputField(
          state = queryState,
          searchBarState = searchBarState,
          onHomeUiAction = onHomeUiAction,
        )
      },
      content = content,
    )
  }
}

@Composable
private fun SearchBarInputField(
  state: TextFieldState,
  searchBarState: SearchBarState,
  onHomeUiAction: (HomeUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  val collapsed = searchBarState.targetValue == SearchBarValue.Expanded
  val coroutineScope = rememberCoroutineScope()

  InputField(
    modifier = modifier,
    textFieldState = state,
    searchBarState = searchBarState,
    onSearch = { query ->
      onHomeUiAction(Search(query))
      keyboardController?.hide()
    },
    enabled = true,
    placeholder = { SearchPlaceholder() },
    leadingIcon = {
      AnimatedVisibility(
        visible = collapsed,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        BackButton(onClick = {
          coroutineScope.launch { searchBarState.animateToCollapsed() }
          onHomeUiAction(BackClick)
        })
      }
      AnimatedVisibility(
        visible = !collapsed,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        MenuButton(onHomeUiAction = onHomeUiAction)
      }
    },
    trailingIcon = {
      AnimatedVisibility(
        visible = collapsed && state.text.isNotEmpty(),
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        ClearButton(onHomeUiAction = onHomeUiAction)
      }
    },
  )
}

@Composable
private fun SearchPlaceholder() = Text(stringResource(Res.string.search_screen_search_placeholder))

@Composable
private fun BackButton(onClick: () -> Unit) {
  IconButton(
    onClick = onClick,
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowBack,
      contentDescription = null,
    )
  }
}

@Composable
private fun MenuButton(onHomeUiAction: (HomeUiAction) -> Unit) {
  IconButton(
    onClick = { onHomeUiAction(MenuClick) },
  ) {
    Icon(
      imageVector = Icons.Filled.Menu,
      contentDescription = null,
    )
  }
}

@Composable
private fun ClearButton(onHomeUiAction: (HomeUiAction) -> Unit) {
  IconButton(
    onClick = { onHomeUiAction(ClearClick) },
  ) {
    Icon(
      imageVector = Icons.Filled.Clear,
      contentDescription = null,
    )
  }
}

@Composable
private fun ShowingResults(
  viewState: HomeViewState.ShowingResults,
  onHomeUiAction: (HomeUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Box {
  if (viewState.hasNoResults || viewState.allResultsFiltered) {
    NoResultsError()
  }
  SearchResultsList(
    modifier = modifier,
    viewState = viewState,
    onHomeUiAction = onHomeUiAction,
  )
}

@Composable
private fun SearchResultsList(
  viewState: HomeViewState.ShowingResults,
  onHomeUiAction: (HomeUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = LazyColumn(modifier = modifier) {
  item(key = "filters") {
    FilterRow(
      areaFilterSelected = viewState.areaFilterSelected,
      climbFilterSelected = viewState.climbFilterSelected,
      onHomeUiAction = onHomeUiAction,
    )
  }
  if (viewState.climbSearchResults.isNotEmpty() && viewState.allFiltersSelected) {
    item(key = "search-header") { ClimbSearchResultsHeader(modifier = Modifier.animateItem()) }
  }
  if (viewState.climbFilterSelected) {
    itemsIndexed(
      items = viewState.climbSearchResults,
      key = { _, item -> item.id },
    ) { index, searchResult ->
      ClimbSearchResult(
        modifier = Modifier.animateItem(),
        result = searchResult,
        onHomeUiAction = onHomeUiAction,
      )

      if (index < viewState.climbSearchResults.size - 1) {
        HorizontalDivider(
          modifier = Modifier.padding(horizontal = 16.dp)
            .animateItem(),
        )
      }
    }
  }
  if (viewState.areaSearchResults.isNotEmpty() && viewState.allFiltersSelected) {
    item(key = "area-header") { AreaSearchResultsHeader(modifier = Modifier.animateItem()) }
  }
  if (viewState.areaFilterSelected) {
    itemsIndexed(
      items = viewState.areaSearchResults,
      key = { _, item -> item.id },
    ) { index, areaSearchResult ->
      AreaSearchResult(
        modifier = Modifier.animateItem(),
        result = areaSearchResult,
        onHomeUiAction = onHomeUiAction,
      )
      if (index < viewState.areaSearchResults.size - 1) {
        HorizontalDivider(
          modifier = Modifier.padding(horizontal = 16.dp)
            .animateItem(),
        )
      }
    }
  }
  item("nav-bar-padding") {
    Spacer(
      modifier = Modifier.navigationBarsPadding()
        .imePadding(),
    )
  }
}

@Composable
private fun SearchHistoryList(
  history: List<String>,
  onHomeUiAction: (HomeUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = LazyColumn(modifier = modifier) {
  items(history) {
    SearchHistoryEntry(text = it, onHomeUiAction = onHomeUiAction)
  }
  item("nav-bar-padding") {
    Spacer(
      modifier = Modifier.navigationBarsPadding()
        .imePadding(),
    )
  }
}

@Composable
private fun SearchHistoryEntry(
  text: String,
  onHomeUiAction: (HomeUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  val keyboardController = LocalSoftwareKeyboardController.current

  ListItem(
    modifier = modifier
      .clickable {
        keyboardController?.hide()
        onHomeUiAction(SearchHistoryEntryClick(text))
      },
    leadingContent = {
      Icon(
        imageVector = Icons.Filled.History,
        contentDescription = null,
      )
    },
    colors = ListItemDefaults.colors(
      containerColor = Color.Transparent,
    ),
  ) {
    Text(text)
  }
}

@Composable
private fun FilterRow(
  areaFilterSelected: Boolean,
  climbFilterSelected: Boolean,
  onHomeUiAction: (HomeUiAction) -> Unit,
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
    modifier = Modifier.animateContentSize(),
    selected = areaFilterSelected,
    onClick = { onHomeUiAction(AreaFilterClick) },
    label = { Text(stringResource(Res.string.search_screen_area_filter_text)) },
    leadingIcon = {
      AnimatedVisibility(
        visible = areaFilterSelected,
      ) {
        Icon(
          imageVector = Icons.Filled.Check,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }
    },
  )

  Spacer(modifier = Modifier.width(8.dp))

  FilterChip(
    modifier = Modifier.animateContentSize(),
    selected = climbFilterSelected,
    onClick = { onHomeUiAction(ClimbFilterClick) },
    label = { Text(stringResource(Res.string.search_screen_climb_filter_text)) },
    leadingIcon = {
      AnimatedVisibility(
        visible = climbFilterSelected,
      ) {
        Icon(
          imageVector = Icons.Filled.Check,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }
    },
  )
}

@Composable
private fun AreaSearchResultsHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier.padding(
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
  onHomeUiAction: (HomeUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  val keyboardController = LocalSoftwareKeyboardController.current

  ListItem(
    modifier = modifier.clickable {
      keyboardController?.hide()
      onHomeUiAction(AreaSearchResultClick(result.id))
    },
    colors = ListItemDefaults.colors(
      containerColor = Color.Transparent,
    ),
  ) {
    AreaSearchResultTitle(result)
  }
}

@Composable
private fun AreaSearchResultTitle(result: AreaSearchResult) {
  val lastPathTokenStartIndex = result.pathText.length - result.pathTokens.last().length
  val spanStyles = listOf(
    AnnotatedString.Range(
      item = SpanStyle(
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
private fun ClimbSearchResultsHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier.padding(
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
  onHomeUiAction: (HomeUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  val keyboardController = LocalSoftwareKeyboardController.current

  ListItem(
    modifier = modifier.clickable {
      keyboardController?.hide()
      onHomeUiAction(ClimbSearchResultClick(result.id))
    },
    overlineContent = {
      Text(
        text = result.pathText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    supportingContent = { Text(result.subtitle) },
    colors = ListItemDefaults.colors(
      containerColor = Color.Transparent,
    ),
  ) {
    Text(result.name)
  }
}

@Composable
private fun SatelliteButton(
  enabled: Boolean,
  onHomeUiAction: (HomeUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  SmallFloatingActionButton(
    modifier = modifier,
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    onClick = { onHomeUiAction(SatelliteButtonClick) },
  ) {
    Icon(
      imageVector = if (enabled) Icons.Filled.Landscape else Icons.Outlined.Landscape,
      contentDescription = null,
    )
  }
}

@Composable
private fun Compass(
  mapBearing: Double,
  onHomeUiAction: (HomeUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  SmallFloatingActionButton(
    modifier = modifier,
    shape = CircleShape,
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    onClick = { onHomeUiAction(CompassClick) },
  ) {
    Icon(
      modifier = Modifier.rotate(-mapBearing.toFloat()),
      painter = painterResource(Res.drawable.ic_compass),
      contentDescription = null,
    )
  }
}

@Composable
private fun UserLocationButton(
  modifier: Modifier = Modifier,
  onHomeUiAction: (HomeUiAction) -> Unit,
) = Box(modifier = modifier) {
  FloatingActionButton(
    modifier = Modifier.align(Alignment.CenterEnd),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    onClick = { onHomeUiAction(UserLocationClick) },
  ) {
    Icon(
      imageVector = Icons.Filled.MyLocation,
      contentDescription = null,
    )
  }
}

@Composable
private fun NoResultsError() = Box(modifier = Modifier.fillMaxSize()) {
  ErrorPlaceholder(
    modifier = Modifier.align(Alignment.Center)
      .imePadding(),
    image = Icons.Rounded.Search,
    message = stringResource(Res.string.search_screen_no_results_message),
  )
}

@Composable
private fun NetworkError(
  loading: Boolean,
  onHomeUiAction: (HomeUiAction) -> Unit,
) = Box(modifier = Modifier.fillMaxSize()) {
  ErrorPlaceholder(
    modifier = Modifier.align(Alignment.Center)
      .imePadding(),
    image = Icons.Rounded.WifiOff,
    message = stringResource(Res.string.common_network_error_message),
    enabled = !loading,
    showRetry = true,
    onRetryClick = { onHomeUiAction(RetryClick) },
  )
}

@Composable
private fun UnknownError(
  loading: Boolean,
  onHomeUiAction: (HomeUiAction) -> Unit,
) = Box(modifier = Modifier.fillMaxSize()) {
  ErrorPlaceholder(
    modifier = Modifier.align(Alignment.Center)
      .imePadding(),
    image = Icons.Rounded.Warning,
    message = stringResource(Res.string.common_generic_error_message),
    enabled = !loading,
    showRetry = true,
    onRetryClick = { onHomeUiAction(RetryClick) },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun InactivePreview() = OpenBetaTheme {
  HomeScreenContent(
    navDrawerState = rememberDrawerState(
      initialValue = DrawerValue.Closed,
    ),
    bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    searchBarState = rememberSearchBarState(),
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
    searchBarState = rememberSearchBarState(initialValue = SearchBarValue.Expanded),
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
    searchBarState = rememberSearchBarState(initialValue = SearchBarValue.Expanded),
    loading = false,
    searchQuery = TextFieldState("Atlantis"),
    viewState = HomeViewState.ShowingResults(
      climbSearchResults = listOf(
        ClimbSearchResult(
          id = "c1",
          name = "Atlantis",
          path = listOf("USA", "Utah", "Southwest Utah", "Saint George", "Black Rocks", "Shady Side"),
          grade = "5.10b",
          type = "sport",
        ),
      ),
      areaSearchResults = listOf(
        AreaSearchResult(
          id = "a1",
          name = "Atlantis",
          pathTokens = listOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis"),
          totalClimbs = 50,
        ),
        AreaSearchResult(
          id = "a2",
          name = "Atlantis Area",
          pathTokens = listOf(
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
    searchBarState = rememberSearchBarState(initialValue = SearchBarValue.Expanded),
    loading = false,
    searchQuery = TextFieldState(),
    viewState = HomeViewState.ShowingHistory(
      searchHistory = listOf(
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
private fun NetworkErrorPreview() = OpenBetaTheme {
  HomeScreenContent(
    navDrawerState = rememberDrawerState(
      initialValue = DrawerValue.Closed,
    ),
    bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    searchBarState = rememberSearchBarState(initialValue = SearchBarValue.Expanded),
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
    searchBarState = rememberSearchBarState(initialValue = SearchBarValue.Expanded),
    loading = false,
    searchQuery = TextFieldState(),
    viewState = HomeViewState.UnknownError,
    mapViewState = MapViewState(),
    navDrawerViewState = NavDrawerViewState(),
    onHomeUiAction = {},
    onNavDrawerUiAction = {},
  )
}
