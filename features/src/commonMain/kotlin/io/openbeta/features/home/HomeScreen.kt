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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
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
import androidx.compose.material3.SheetValue.Hidden
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sargunv.maplibrecompose.compose.rememberCameraState
import io.openbeta.data.search.AreaSearchResult
import io.openbeta.data.search.ClimbSearchResult
import io.openbeta.features.common.CragMap
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.features.map.defaultMapCameraPosition
import io.openbeta.features.navdrawer.NavDrawer
import io.openbeta.features.navdrawer.NavDrawerViewState
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.animation.fadeIn
import io.openbeta.ui.common.systembar.SystemBarsController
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

// This allows us to call functions on the viewmodel without adding lambda parameters to every Composable function
private val LocalActionHandler = compositionLocalOf<HomeActionHandler> { object : HomeActionHandler {} }

@Serializable
class HomeScreen : Screen {

  // This allows retrieval of HomeViewModel.savedStateHandle without exposing the internal HomeViewModel class
  @Composable
  fun getViewModelSavedStateHandle(viewModelStoreOwner: ViewModelStoreOwner) =
    koinViewModel<HomeViewModel>(viewModelStoreOwner = viewModelStoreOwner).savedStateHandle

  @OptIn(ExperimentalMaterial3Api::class)
  @Composable
  override fun Content() {
    val viewModel = koinViewModel<HomeViewModel>()
    val systemBarsController = koinInject<SystemBarsController>()

    val searchExpanded by viewModel.searchExpanded.collectAsStateWithLifecycle()
    val isOffline by viewModel.isOffline.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val mapViewState by viewModel.mapViewState.collectAsStateWithLifecycle()
    val navDrawerViewState by viewModel.navDrawerViewState.collectAsStateWithLifecycle()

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

    val lightStatusBars by remember {
      derivedStateOf {
        mapViewState.satelliteEnabled && !searchExpanded && !navDrawerState.isOpen && !navDrawerState.isAnimationRunning
      }
    }
    LaunchedEffect(lightStatusBars) {
      if (lightStatusBars) {
        systemBarsController.setLightIcons()
      } else {
        systemBarsController.resetIconColor()
      }
    }

    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      HomeScreenContent(
        navDrawerState = navDrawerState,
        bottomSheetScaffoldState = bottomSheetScaffoldState,
        isOffline = isOffline,
        loading = loading,
        searchQuery = viewModel.searchQuery,
        searchExpanded = searchExpanded,
        viewState = viewState,
        mapViewState = mapViewState,
        navDrawerViewState = navDrawerViewState,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreenContent(
  navDrawerState: DrawerState,
  bottomSheetScaffoldState: BottomSheetScaffoldState,
  isOffline: Boolean,
  loading: Boolean,
  searchQuery: TextFieldState,
  searchExpanded: Boolean,
  viewState: HomeViewState,
  mapViewState: MapViewState,
  navDrawerViewState: NavDrawerViewState,
) = ModalNavigationDrawer(
  drawerState = navDrawerState,
  drawerContent = {
    NavDrawer(
      actionHandler = LocalActionHandler.current,
      viewState = navDrawerViewState,
    )
  },
  gesturesEnabled = navDrawerState.isOpen,
) {
  val actionHandler = LocalActionHandler.current

  BottomSheetScaffold(
    scaffoldState = bottomSheetScaffoldState,
    sheetPeekHeight = 0.dp,
    sheetContent = {
      mapViewState.selectedArea?.let { area ->
        CragMapBottomSheet(
          modifier = Modifier.animateContentSize(),
          area = area,
          onViewAreaClick = { actionHandler.onBottomSheetAreaClicked(it) },
        )
      }
    },
    sheetTonalElevation = 8.dp,
    sheetShadowElevation = 8.dp,
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val mapCameraState = rememberCameraState(firstPosition = defaultMapCameraPosition)
      CragMap(
        modifier = Modifier.fillMaxSize(),
        cameraState = mapCameraState,
        displayCurrentLocation = mapViewState.displayCurrentLocation,
        theme = mapViewState.theme,
        satelliteEnabled = mapViewState.satelliteEnabled,
        deviceLocation = mapViewState.deviceLocation,
        onAreaClick = { actionHandler.onCragMapAreaClick(it) },
      )

      Column(
        modifier = Modifier
          .wrapContentHeight()
          .align(Alignment.TopCenter),
      ) {
        SearchBar(
          queryState = searchQuery,
          expanded = searchExpanded,
        ) {
          AnimatedVisibility(loading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          }
          when (viewState) {
            is HomeViewState.ShowingHistory -> SearchHistoryList(
              modifier = Modifier.fillMaxSize(),
              isOffline = isOffline,
              history = viewState.searchHistory,
            )

            is HomeViewState.ShowingResults -> ShowingResults(
              modifier = Modifier.fillMaxSize(),
              isOffline = isOffline,
              viewState = viewState,
            )

            is HomeViewState.NetworkError -> NetworkError(loading = loading)

            is HomeViewState.UnknownError -> UnknownError(loading = loading)
          }
        }

        AnimatedVisibility(
          modifier = Modifier.align(Alignment.End),
          visible = !searchExpanded,
        ) {
          SatelliteButton(
            modifier = Modifier.padding(top = 16.dp),
            enabled = mapViewState.satelliteEnabled,
          )
        }

        AnimatedVisibility(
          modifier = Modifier.align(Alignment.End),
          visible = !searchExpanded,
        ) {
          Compass(
            modifier = Modifier.padding(top = 8.dp),
            mapBearing = mapCameraState.position.bearing,
          )
        }
      }

      AnimatedVisibility(mapViewState.displayCurrentLocation && !searchExpanded) {
        val bottomSheetState = bottomSheetScaffoldState.bottomSheetState
        val density = LocalDensity.current
        val navBarPadding = WindowInsets.navigationBars.getBottom(density)
        var fabHeight by remember { mutableStateOf(0) }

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
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(
  modifier: Modifier = Modifier,
  queryState: TextFieldState,
  expanded: Boolean,
  content: @Composable ColumnScope.() -> Unit,
) {
  val actionHandler = LocalActionHandler.current
  SearchBar(
    inputField = {
      SearchBarInputField(
        state = queryState,
        expanded = expanded,
      )
    },
    expanded = expanded,
    onExpandedChange = { actionHandler.onSearchExpandedChange(it) },
    modifier = modifier,
    shadowElevation = 4.dp,
    content = content,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBarInputField(
  modifier: Modifier = Modifier,
  state: TextFieldState,
  expanded: Boolean,
) {
  val actionHandler = LocalActionHandler.current
  val keyboardController = LocalSoftwareKeyboardController.current

  InputField(
    modifier = modifier,
    state = state,
    onSearch = {
      actionHandler.onSearch(it)
      keyboardController?.hide()
    },
    expanded = expanded,
    onExpandedChange = { actionHandler.onSearchExpandedChange(it) },
    enabled = true,
    placeholder = { SearchPlaceholder() },
    leadingIcon = {
      AnimatedVisibility(
        visible = expanded,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        BackButton()
      }
      AnimatedVisibility(
        visible = !expanded,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        MenuButton()
      }
    },
    trailingIcon = {
      AnimatedVisibility(
        visible = expanded && state.text.isNotEmpty(),
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        ClearButton()
      }
    },
  )
}

@Composable
private fun SearchPlaceholder() = Text(stringResource(Res.string.search_screen_search_placeholder))

@Composable
private fun BackButton() {
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = { actionHandler.onBackClick() },
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Default.ArrowBack,
      contentDescription = null,
    )
  }
}

@Composable
private fun MenuButton() {
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = { actionHandler.onMenuClick() },
  ) {
    Icon(
      imageVector = Icons.Default.Menu,
      contentDescription = null,
    )
  }
}

@Composable
private fun ClearButton() {
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = { actionHandler.onClearClick() },
  ) {
    Icon(
      imageVector = Icons.Default.Clear,
      contentDescription = null,
    )
  }
}

@Composable
private fun ShowingResults(
  modifier: Modifier,
  isOffline: Boolean,
  viewState: HomeViewState.ShowingResults,
) = Box {
  if (viewState.hasNoResults || viewState.allResultsFiltered) {
    NoResultsError()
  }
  SearchResultsList(
    modifier = modifier,
    isOffline = isOffline,
    viewState = viewState,
  )
}

@Composable
private fun SearchResultsList(
  modifier: Modifier = Modifier,
  isOffline: Boolean,
  viewState: HomeViewState.ShowingResults,
) = LazyColumn(modifier = modifier) {
  item(key = "filters") {
    FilterRow(
      areaFilterSelected = viewState.areaFilterSelected,
      climbFilterSelected = viewState.climbFilterSelected,
    )
  }
  if (isOffline) {
    item("offline-card") {
      OfflineCard(
        modifier = Modifier.animateItem(),
      )
    }
  }
  if (viewState.climbSearchResults.isNotEmpty() && viewState.allFiltersSelected) {
    item(key = "search-header") { ClimbSearchResultsHeader(modifier = Modifier.animateItem()) }
  }
  if (viewState.climbFilterSelected) {
    itemsIndexed(
      viewState.climbSearchResults,
      key = { _, item -> item.id },
    ) { index, searchResult ->
      ClimbSearchResult(
        modifier = Modifier.animateItem(),
        result = searchResult,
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
      viewState.areaSearchResults,
      key = { _, item -> item.id },
    ) { index, areaSearchResult ->
      AreaSearchResult(
        modifier = Modifier.animateItem(),
        result = areaSearchResult,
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
private fun OfflineCard(
  modifier: Modifier = Modifier,
) = Card(
  modifier = modifier.fillMaxWidth()
    .wrapContentHeight()
    .padding(
      start = 16.dp,
      end = 16.dp,
    ),
  colors = CardDefaults.cardColors(
    containerColor = MaterialTheme.colorScheme.errorContainer,
  ),
) {
  Text(
    modifier = Modifier.padding(8.dp),
    text = "No internet connection. Only downloaded areas will be displayed.",
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onErrorContainer,
  )
}

@Composable
private fun SearchHistoryList(
  modifier: Modifier,
  isOffline: Boolean,
  history: List<String>,
) = LazyColumn(modifier = modifier) {
  if (isOffline) {
    item("offline-card") {
      OfflineCard(
        modifier = Modifier.padding(top = 16.dp)
          .animateItem(),
      )
    }
  }
  items(
    items = history,
    key = { it },
  ) {
    SearchHistoryEntry(text = it)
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
  modifier: Modifier = Modifier,
  text: String,
) {
  val actionHandler = LocalActionHandler.current
  val keyboardController = LocalSoftwareKeyboardController.current

  ListItem(
    modifier = modifier
      .clickable {
        keyboardController?.hide()
        actionHandler.onSearchHistoryEntryClick(text)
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
) = Row(
  modifier = Modifier
    .fillMaxWidth()
    .padding(
      horizontal = 16.dp,
      vertical = 8.dp,
    )
    .wrapContentHeight(),
) {
  val actionHandler = LocalActionHandler.current

  FilterChip(
    modifier = Modifier.animateContentSize(),
    selected = areaFilterSelected,
    onClick = { actionHandler.onAreaFilterClick() },
    label = { Text(stringResource(Res.string.search_screen_area_filter_text)) },
    leadingIcon = {
      AnimatedVisibility(
        visible = areaFilterSelected,
      ) {
        Icon(
          imageVector = Icons.Default.Check,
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
    onClick = { actionHandler.onClimbFilterClick() },
    label = { Text(stringResource(Res.string.search_screen_climb_filter_text)) },
    leadingIcon = {
      AnimatedVisibility(
        visible = climbFilterSelected,
      ) {
        Icon(
          imageVector = Icons.Default.Check,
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
  modifier: Modifier,
  result: AreaSearchResult,
) {
  val actionHandler = LocalActionHandler.current
  val keyboardController = LocalSoftwareKeyboardController.current

  ListItem(
    modifier = modifier.clickable {
      keyboardController?.hide()
      actionHandler.onAreaSearchResultClick(result.id)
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
  modifier: Modifier,
  result: ClimbSearchResult,
) {
  val actionHandler = LocalActionHandler.current
  val keyboardController = LocalSoftwareKeyboardController.current

  ListItem(
    modifier = modifier.clickable {
      keyboardController?.hide()
      actionHandler.onClimbSearchResultClick(result.id)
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
private fun SatelliteButton(
  modifier: Modifier = Modifier,
  enabled: Boolean,
) {
  val actionHandler = LocalActionHandler.current
  SmallFloatingActionButton(
    modifier = modifier,
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    onClick = { actionHandler.onSatelliteButtonClick() },
  ) {
    Icon(
      imageVector = if (enabled) Icons.Filled.Landscape else Icons.Outlined.Landscape,
      contentDescription = null,
    )
  }
}

@Composable
private fun Compass(
  modifier: Modifier = Modifier,
  mapBearing: Double,
) {
  val actionHandler = LocalActionHandler.current
  SmallFloatingActionButton(
    modifier = modifier,
    shape = CircleShape,
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    onClick = { actionHandler.onCompassClick() },
  ) {
    Icon(
      modifier = Modifier.rotate(-mapBearing.toFloat()),
      painter = painterResource(Res.drawable.ic_compass),
      contentDescription = null,
    )
  }
}

@Composable
private fun UserLocationButton(modifier: Modifier = Modifier) = Box(modifier = modifier) {
  val actionHandler = LocalActionHandler.current
  FloatingActionButton(
    modifier = Modifier.align(Alignment.CenterEnd),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    onClick = { actionHandler.onUserLocationClick() },
  ) {
    Icon(
      imageVector = Icons.Default.MyLocation,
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
private fun NetworkError(loading: Boolean) = Box(modifier = Modifier.fillMaxSize()) {
  val actionHandler = LocalActionHandler.current
  ErrorPlaceholder(
    modifier = Modifier.align(Alignment.Center)
      .imePadding(),
    image = Icons.Rounded.WifiOff,
    message = stringResource(Res.string.common_network_error_message),
    enabled = !loading,
    showRetry = true,
    onRetryClick = { actionHandler.onRetryClick() },
  )
}

@Composable
private fun UnknownError(loading: Boolean) = Box(modifier = Modifier.fillMaxSize()) {
  val actionHandler = LocalActionHandler.current
  ErrorPlaceholder(
    modifier = Modifier.align(Alignment.Center)
      .imePadding(),
    image = Icons.Rounded.Warning,
    message = stringResource(Res.string.common_generic_error_message),
    enabled = !loading,
    showRetry = true,
    onRetryClick = { actionHandler.onRetryClick() },
  )
}
