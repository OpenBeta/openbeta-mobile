package io.openbeta.features.downloads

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import io.openbeta.data.area.DownloadedArea
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.filled.Delete
import io.openbeta.features.common.icons.filled.Download
import io.openbeta.features.common.icons.filled.Sync
import io.openbeta.features.common.icons.rounded.Warning
import io.openbeta.features.downloads.DownloadsUiAction.AreaClick
import io.openbeta.features.downloads.DownloadsUiAction.BackClick
import io.openbeta.features.downloads.DownloadsUiAction.DeleteArea
import io.openbeta.features.downloads.DownloadsUiAction.DeleteDialogConfirmClick
import io.openbeta.features.downloads.DownloadsUiAction.DeleteDialogDismissClick
import io.openbeta.features.downloads.DownloadsUiAction.RefreshClick
import io.openbeta.features.downloads.DownloadsUiAction.RetryClick
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthDayYearFormat
import io.openbeta.util.common.numbers.toMb
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_cancel_button_label
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.downloads_screen_delete_action_label
import openbeta.features.generated.resources.downloads_screen_delete_dialog_body
import openbeta.features.generated.resources.downloads_screen_delete_dialog_confirm_button_label
import openbeta.features.generated.resources.downloads_screen_delete_dialog_title
import openbeta.features.generated.resources.downloads_screen_empty_downloads_header
import openbeta.features.generated.resources.downloads_screen_empty_downloads_message
import openbeta.features.generated.resources.downloads_screen_images_included
import openbeta.features.generated.resources.downloads_screen_last_updated
import openbeta.features.generated.resources.downloads_screen_no_images
import openbeta.features.generated.resources.downloads_screen_refresh_button_content_description
import openbeta.features.generated.resources.downloads_screen_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DownloadsScreen(uiState: DownloadsUiState) {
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
      DownloadsContent.Loading -> Loading(modifier = Modifier.fillMaxSize())
      is DownloadsContent.Loaded -> {
        DownloadList(
          modifier = Modifier.padding(top = padding.calculateTopPadding()),
          lazyListState = lazyListState,
          content = content,
          uiState = uiState,
        )

        if (content.areaPendingDelete != null) {
          DeleteConfirmationDialog(
            area = content.areaPendingDelete,
            uiState = uiState,
          )
        }
      }

      DownloadsContent.Error -> Error(uiState = uiState)
    }
  }
}

@Composable
private fun TopAppBar(
  onBackClick: () -> Unit,
  scrollBehavior: TopAppBarScrollBehavior,
) = TopAppBar(
  title = { Text(stringResource(Res.string.downloads_screen_title)) },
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
private fun DownloadList(
  lazyListState: LazyListState,
  content: DownloadsContent.Loaded,
  uiState: DownloadsUiState,
  modifier: Modifier = Modifier,
) = LazyColumn(
  modifier = modifier,
  state = lazyListState,
) {
  if (content.areas.isEmpty()) {
    item("empty-content") { EmptyContent(modifier = Modifier.fillParentMaxSize()) }
    return@LazyColumn
  }

  itemsIndexed(
    items = content.areas,
    key = { _, item -> item.id },
  ) { index, area ->
    DownloadedArea(
      modifier = Modifier.animateItem(),
      area = area,
      isRefreshing = area.id in content.refreshingAreaIds,
      isPendingDelete = area.id == content.areaPendingDelete?.id,
      uiState = uiState,
    )

    if (index < content.areas.size - 1) {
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
    imageVector = Icons.Filled.Download,
    contentDescription = null,
  )
  Text(
    modifier = Modifier.fillMaxWidth()
      .wrapContentHeight(),
    text = stringResource(Res.string.downloads_screen_empty_downloads_header),
    style = MaterialTheme.typography.headlineSmall,
    textAlign = TextAlign.Center,
  )
  Text(
    modifier = Modifier.padding(horizontal = 16.dp),
    text = stringResource(Res.string.downloads_screen_empty_downloads_message),
    style = MaterialTheme.typography.bodyMedium,
    textAlign = TextAlign.Center,
  )
}

@Composable
private fun DownloadedArea(
  area: DownloadedArea,
  isRefreshing: Boolean,
  isPendingDelete: Boolean,
  uiState: DownloadsUiState,
  modifier: Modifier = Modifier,
) {
  val swipeState = rememberSwipeToDismissBoxState()
  LaunchedEffect(isPendingDelete) {
    // Brings the area back when the delete dialog is closed
    if (!isPendingDelete) swipeState.reset()
  }

  SwipeToDismissBox(
    modifier = modifier,
    state = swipeState,
    enableDismissFromStartToEnd = false,
    gesturesEnabled = !isRefreshing,
    onDismiss = { uiState.onAction(DeleteArea(area)) },
    backgroundContent = { SwipeToDismissBackground() },
  ) {
    DownloadedAreaListItem(
      area = area,
      isRefreshing = isRefreshing,
      uiState = uiState,
    )
  }
}

@Composable
private fun DownloadedAreaListItem(
  area: DownloadedArea,
  isRefreshing: Boolean,
  uiState: DownloadsUiState,
) {
  val deleteLabel = stringResource(Res.string.downloads_screen_delete_action_label)

  ListItem(
    modifier = Modifier
      .semantics {
        // Swiping is not available to screen readers
        if (!isRefreshing) {
          customActions = listOf(
            CustomAccessibilityAction(deleteLabel) {
              uiState.onAction(DeleteArea(area))
              true
            },
          )
        }
      }
      .clickable { uiState.onAction(AreaClick(area)) },
    overlineContent = { LastUpdated(area) },
    supportingContent = { DownloadedAreaSubtitle(area) },
    trailingContent = {
      RefreshButton(
        isRefreshing = isRefreshing,
        onClick = { uiState.onAction(RefreshClick(area)) },
      )
    },
  ) {
    DownloadedAreaTitle(area)
  }
}

@Composable
private fun LastUpdated(area: DownloadedArea) = Text(
  text = stringResource(
    resource = Res.string.downloads_screen_last_updated,
    formatArgs = arrayOf(area.lastUpdated.monthDayYearFormat()),
  ),
)

@Composable
private fun DownloadedAreaSubtitle(area: DownloadedArea) {
  val subtitle = if (area.includesImages) {
    stringResource(
      resource = Res.string.downloads_screen_images_included,
      formatArgs = arrayOf(area.imageByteSum.toMb()),
    )
  } else {
    stringResource(Res.string.downloads_screen_no_images)
  }
  Text(subtitle)
}

@Composable
private fun RefreshButton(
  isRefreshing: Boolean,
  onClick: () -> Unit,
) = IconButton(
  onClick = onClick,
  enabled = !isRefreshing,
) {
  if (isRefreshing) {
    CircularProgressIndicator(
      modifier = Modifier.size(24.dp),
      strokeWidth = 2.dp,
    )
  } else {
    Icon(
      imageVector = Icons.Filled.Sync,
      contentDescription = stringResource(Res.string.downloads_screen_refresh_button_content_description),
    )
  }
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

@Composable
private fun DownloadedAreaTitle(area: DownloadedArea) {
  val lastPathTokenStartIndex = area.pathText.length - area.path.last().length
  val spanStyles = listOf(
    AnnotatedString.Range(
      item = SpanStyle(
        fontWeight = FontWeight.Bold,
      ),
      start = lastPathTokenStartIndex,
      end = area.pathText.length,
    ),
  )

  val titleString = AnnotatedString(
    text = area.pathText,
    spanStyles = spanStyles,
  )

  Text(
    text = titleString,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun DeleteConfirmationDialog(
  area: DownloadedArea,
  uiState: DownloadsUiState,
) = AlertDialog(
  onDismissRequest = { uiState.onAction(DeleteDialogDismissClick) },
  title = { Text(text = stringResource(Res.string.downloads_screen_delete_dialog_title)) },
  text = {
    Text(
      text = stringResource(
        resource = Res.string.downloads_screen_delete_dialog_body,
        formatArgs = arrayOf(area.name),
      ),
    )
  },
  confirmButton = {
    TextButton(onClick = { uiState.onAction(DeleteDialogConfirmClick) }) {
      Text(text = stringResource(Res.string.downloads_screen_delete_dialog_confirm_button_label))
    }
  },
  dismissButton = {
    TextButton(onClick = { uiState.onAction(DeleteDialogDismissClick) }) {
      Text(text = stringResource(Res.string.common_cancel_button_label))
    }
  },
)

@Composable
private fun Loading(modifier: Modifier = Modifier) = Box(
  modifier = modifier,
  contentAlignment = Alignment.Center,
) {
  CircularProgressIndicator()
}

@Composable
private fun Error(
  uiState: DownloadsUiState,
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

@PreviewLightDark
@Composable
private fun DownloadsPreview(
  @PreviewParameter(DownloadsPreviewParameterProvider::class) uiState: DownloadsUiState,
) = OpenBetaTheme {
  DownloadsScreen(uiState = uiState)
}
