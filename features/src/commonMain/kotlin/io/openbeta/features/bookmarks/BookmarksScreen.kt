package io.openbeta.features.bookmarks

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import io.openbeta.data.bookmark.Bookmark
import io.openbeta.features.bookmarks.BookmarksUiAction.AreaBookmarkClick
import io.openbeta.features.bookmarks.BookmarksUiAction.BackClick
import io.openbeta.features.bookmarks.BookmarksUiAction.ClimbBookmarkClick
import io.openbeta.features.bookmarks.BookmarksUiAction.DeleteAreaBookmark
import io.openbeta.features.bookmarks.BookmarksUiAction.DeleteClimbBookmark
import io.openbeta.features.bookmarks.BookmarksUiAction.RetryClick
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.filled.Delete
import io.openbeta.features.common.icons.outlined.Bookmarks
import io.openbeta.features.common.icons.rounded.Warning
import io.openbeta.ui.common.theme.OpenBetaTheme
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

@Composable
internal fun BookmarksScreen(uiState: BookmarksUiState) {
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
        onBackClick = { uiState.onAction(BackClick) },
        scrollBehavior = scrollBehavior,
      )
    },
  ) { padding ->
    when (val content = uiState.content) {
      BookmarksContent.Loading -> Loading()
      is BookmarksContent.Loaded -> BookmarkList(
        modifier = Modifier.padding(top = padding.calculateTopPadding()),
        lazyListState = lazyListState,
        content = content,
        uiState = uiState,
      )

      BookmarksContent.Error -> Error(uiState = uiState)
    }
  }
}

@Composable
private fun TopAppBar(
  onBackClick: () -> Unit,
  scrollBehavior: TopAppBarScrollBehavior,
) = TopAppBar(
  title = { Text(stringResource(Res.string.bookmarks_screen_title)) },
  navigationIcon = { BackButton(onClick = onBackClick) },
  scrollBehavior = scrollBehavior,
)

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
private fun BookmarkList(
  lazyListState: LazyListState,
  content: BookmarksContent.Loaded,
  uiState: BookmarksUiState,
  modifier: Modifier = Modifier,
) = LazyColumn(
  modifier = modifier,
  state = lazyListState,
) {
  if (content.areaBookmarks.isEmpty() && content.climbBookmarks.isEmpty()) {
    item("empty-content") { EmptyContent(modifier = Modifier.fillParentMaxSize()) }
    return@LazyColumn
  }

  if (content.climbBookmarks.isNotEmpty()) {
    item("climb-bookmarks-header") { ClimbBookmarksHeader() }
  }
  itemsIndexed(
    items = content.climbBookmarks,
    key = { _, item -> item.id },
  ) { index, bookmark ->
    ClimbBookmark(
      modifier = Modifier.animateItem(),
      bookmark = bookmark,
      uiState = uiState,
    )

    if (index < content.climbBookmarks.size - 1) {
      HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
    }
  }
  if (content.areaBookmarks.isNotEmpty()) {
    item("area-bookmarks-header") { AreaBookmarksHeader() }
  }
  itemsIndexed(
    items = content.areaBookmarks,
    key = { _, item -> item.id },
  ) { index, bookmark ->
    AreaBookmark(
      modifier = Modifier.animateItem(),
      bookmark = bookmark,
      uiState = uiState,
    )

    if (index < content.areaBookmarks.size - 1) {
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
private fun AreaBookmark(
  bookmark: Bookmark.AreaBookmark,
  uiState: BookmarksUiState,
  modifier: Modifier = Modifier,
) = SwipeToDismissBox(
  modifier = modifier,
  state = rememberSwipeToDismissBoxState(),
  enableDismissFromStartToEnd = false,
  onDismiss = { uiState.onAction(DeleteAreaBookmark(bookmark.id)) },
  backgroundContent = { SwipeToDismissBackground() },
) {
  ListItem(
    modifier = Modifier.clickable { uiState.onAction(AreaBookmarkClick(bookmark)) },
  ) {
    AreaBookmarkTitle(bookmark)
  }
}

@Composable
private fun AreaBookmarkTitle(bookmark: Bookmark.AreaBookmark) {
  val lastPathTokenStartIndex = bookmark.pathText.length - bookmark.path.last().length
  val spanStyles = listOf(
    AnnotatedString.Range(
      item = SpanStyle(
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
private fun ClimbBookmark(
  bookmark: Bookmark.ClimbBookmark,
  uiState: BookmarksUiState,
  modifier: Modifier = Modifier,
) = SwipeToDismissBox(
  modifier = modifier,
  state = rememberSwipeToDismissBoxState(),
  enableDismissFromStartToEnd = false,
  onDismiss = { uiState.onAction(DeleteClimbBookmark(bookmark.id)) },
  backgroundContent = { SwipeToDismissBackground() },
) {
  ListItem(
    modifier = Modifier.clickable { uiState.onAction(ClimbBookmarkClick(bookmark)) },
    overlineContent = {
      Text(
        text = bookmark.pathText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    supportingContent = { ClimbBookmarkSubtitle(bookmark) },
  ) {
    Text(bookmark.name)
  }
}

@Composable
private fun ClimbBookmarkSubtitle(bookmark: Bookmark.ClimbBookmark) {
  val typeNames = stringArrayResource(Res.array.climb_types)
  val typesText = bookmark.types.joinToString(", ") { typeNames[it.ordinal] }
  val subtitle = listOf(bookmark.grade.orEmpty(), typesText)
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
private fun Error(
  uiState: BookmarksUiState,
  modifier: Modifier = Modifier,
) {
  ErrorPlaceholder(
    modifier = modifier.fillMaxSize(),
    image = Icons.Rounded.Warning,
    message = stringResource(Res.string.common_generic_error_message),
    showRetry = true,
    onRetryClick = { uiState.onAction(RetryClick) },
  )
}

@Composable
private fun SwipeToDismissBackground() = Box(
  modifier = Modifier
    .fillMaxSize()
    .background(MaterialTheme.colorScheme.errorContainer),
  contentAlignment = Alignment.CenterEnd,
) {
  Icon(
    imageVector = Icons.Filled.Delete,
    contentDescription = null,
    tint = MaterialTheme.colorScheme.onErrorContainer,
    modifier = Modifier
      .wrapContentSize()
      .padding(end = 32.dp),
  )
}

@PreviewLightDark
@Composable
private fun BookmarksPreview(
  @PreviewParameter(BookmarksPreviewParameterProvider::class) uiState: BookmarksUiState,
) = OpenBetaTheme {
  BookmarksScreen(uiState = uiState)
}
