package io.openbeta.features.bookmarks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.bookmark.Bookmark
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.navigation.Screen
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.bookmarks_screen_areas_header
import openbeta.features.generated.resources.bookmarks_screen_climbs_header
import openbeta.features.generated.resources.bookmarks_screen_empty_bookmarks_header
import openbeta.features.generated.resources.bookmarks_screen_empty_bookmarks_message
import openbeta.features.generated.resources.bookmarks_screen_title
import openbeta.features.generated.resources.climb_types
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val LocalActionHandler = compositionLocalOf<BookmarksActionHandler> { object : BookmarksActionHandler {} }

@Serializable
class BookmarksScreen : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<BookmarksViewModel>()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      BookmarksScaffold(viewState = viewState)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BookmarksScaffold(viewState: BookmarksViewState) {
  val lazyListState = rememberLazyListState()
  val topAppBarState = rememberTopAppBarState()
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
    state = topAppBarState,
    canScroll = {
      topAppBarState.collapsedFraction > 0 ||
        lazyListState.canScrollBackward ||
        lazyListState.canScrollForward
    },
  )

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      TopAppBar(
        scrollBehavior = scrollBehavior,
      )
    },
  ) { padding ->
    when (viewState) {
      is BookmarksViewState.Loading -> Loading()
      is BookmarksViewState.Content -> BookmarksScreenContent(
        modifier = Modifier.fillMaxSize()
          .padding(top = padding.calculateTopPadding()),
        lazyListState = lazyListState,
        viewState = viewState,
      )

      is BookmarksViewState.Error -> Error()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(scrollBehavior: TopAppBarScrollBehavior) = TopAppBar(
  title = { Text(stringResource(Res.string.bookmarks_screen_title)) },
  navigationIcon = { BackButton() },
  scrollBehavior = scrollBehavior,
)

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
private fun BookmarksScreenContent(
  modifier: Modifier = Modifier,
  lazyListState: LazyListState,
  viewState: BookmarksViewState.Content,
) = LazyColumn(
  modifier = modifier
    .fillMaxSize(),
  state = lazyListState,
) {
  if (viewState.areaBookmarks.isEmpty() && viewState.climbBookmarks.isEmpty()) {
    item("empty-content") { EmptyContent(modifier = Modifier.fillParentMaxSize()) }
  }
  if (viewState.climbBookmarks.isNotEmpty()) {
    item("climb-bookmarks-header") { ClimbBookmarksHeader() }
  }
  itemsIndexed(
    items = viewState.climbBookmarks,
    key = { index, item -> item.id },
  ) { index, bookmark ->
    ClimbBookmark(bookmark = bookmark)

    if (index < viewState.climbBookmarks.size - 1) {
      HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
    }
  }
  if (viewState.areaBookmarks.isNotEmpty()) {
    item("area-bookmarks-header") { AreaBookmarksHeader() }
  }
  itemsIndexed(
    items = viewState.areaBookmarks,
    key = { index, item -> item.id },
  ) { index, bookmark ->
    AreaBookmark(bookmark = bookmark)

    if (index < viewState.areaBookmarks.size - 1) {
      HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
    }
  }
  item("nav-bar-padding") {
    Spacer(modifier = Modifier.navigationBarsPadding())
  }
}

@Composable
private fun EmptyContent(modifier: Modifier = Modifier) = Column(
  modifier = modifier.padding(16.dp),
  horizontalAlignment = Alignment.CenterHorizontally,
  verticalArrangement = Arrangement.Center,
) {
  Icon(
    modifier = Modifier.size(64.dp)
      .padding(bottom = 16.dp),
    imageVector = Icons.Outlined.Bookmarks,
    contentDescription = null,
  )
  Text(
    modifier = Modifier.fillMaxWidth()
      .wrapContentHeight(),
    text = stringResource(Res.string.bookmarks_screen_empty_bookmarks_header),
    style = MaterialTheme.typography.headlineSmall,
    textAlign = TextAlign.Center,
  )
  Text(
    modifier = Modifier.padding(horizontal = 16.dp),
    text = stringResource(Res.string.bookmarks_screen_empty_bookmarks_message),
    style = MaterialTheme.typography.bodyMedium,
    textAlign = TextAlign.Center,
  )
}

@Composable
private fun AreaBookmarksHeader() = Text(
  modifier = Modifier.padding(
    top = 8.dp,
    start = 16.dp,
    end = 16.dp,
  ),
  text = stringResource(Res.string.bookmarks_screen_areas_header),
  style = MaterialTheme.typography.titleMedium,
  color = MaterialTheme.colorScheme.primary,
)

@Composable
private fun AreaBookmark(bookmark: Bookmark.AreaBookmark) {
  val actionHandler = LocalActionHandler.current

  ListItem(
    modifier = Modifier.clickable { actionHandler.onAreaBookmarkClick(bookmark) },
    headlineContent = { AreaBookmarkTitle(bookmark) },
    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
  )
}

@Composable
private fun AreaBookmarkTitle(bookmark: Bookmark.AreaBookmark) {
  val lastPathTokenStartIndex = bookmark.pathText.length - bookmark.path.last().length
  val spanStyles = listOf(
    AnnotatedString.Range(
      SpanStyle(
        fontWeight = FontWeight.Bold,
      ),
      start = lastPathTokenStartIndex,
      end = bookmark.pathText.length,
    ),
  )

  val titleString = AnnotatedString(
    text = bookmark.pathText,
    spanStyles = spanStyles,
  )

  Text(
    text = titleString,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun ClimbBookmarksHeader() = Text(
  modifier = Modifier.padding(
    top = 8.dp,
    start = 16.dp,
    end = 16.dp,
  ),
  text = stringResource(Res.string.bookmarks_screen_climbs_header),
  style = MaterialTheme.typography.titleMedium,
  color = MaterialTheme.colorScheme.primary,
)

@Composable
private fun ClimbBookmark(bookmark: Bookmark.ClimbBookmark) {
  val actionHandler = LocalActionHandler.current

  ListItem(
    modifier = Modifier.clickable { actionHandler.onClimbBookmarkClick(bookmark) },
    overlineContent = {
      Text(
        text = bookmark.pathText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    headlineContent = { Text(bookmark.name) },
    supportingContent = { ClimbBookmarkSubtitle(bookmark) },
    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
  )
}

@Composable
private fun ClimbBookmarkSubtitle(bookmark: Bookmark.ClimbBookmark) {
  val typeNames = stringArrayResource(Res.array.climb_types)
  val typesText = bookmark.types.joinToString(", ") { typeNames[it.ordinal] }
  val subtitle = listOf(bookmark.grade ?: "", typesText)
    .filter { it.isNotEmpty() }
    .joinToString(" • ")
  Text(subtitle)
}

@Composable
private fun Loading(modifier: Modifier = Modifier) = Box(
  modifier = modifier,
  contentAlignment = Alignment.Center,
) {
  CircularProgressIndicator()
}

@Composable
internal fun Error(modifier: Modifier = Modifier) {
  val actionHandler = LocalActionHandler.current
  ErrorPlaceholder(
    modifier = modifier.fillMaxSize(),
    image = Icons.Rounded.Warning,
    message = stringResource(Res.string.common_generic_error_message),
    showRetry = true,
    onRetryClick = { actionHandler.onRetryClick() },
  )
}
