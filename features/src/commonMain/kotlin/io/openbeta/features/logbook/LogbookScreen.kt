package io.openbeta.features.logbook

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import io.openbeta.data.tick.Tick
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.filled.Delete
import io.openbeta.features.common.icons.filled.Edit
import io.openbeta.features.common.icons.outlined.Book
import io.openbeta.features.logbook.LogbookUiAction.BackClick
import io.openbeta.features.logbook.LogbookUiAction.DeleteTick
import io.openbeta.features.logbook.LogbookUiAction.EditTickClick
import io.openbeta.features.logbook.LogbookUiAction.RetryClick
import io.openbeta.features.logbook.LogbookUiAction.TickClick
import io.openbeta.ui.common.compose.bold
import io.openbeta.ui.common.compose.underline
import io.openbeta.ui.common.compose.url
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthDayYearFormat
import io.openbeta.util.common.date.toLocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_retry_label
import openbeta.features.generated.resources.common_urls_open_beta
import openbeta.features.generated.resources.common_urls_open_beta_no_scheme
import openbeta.features.generated.resources.logbook_screen_empty_ticks_header
import openbeta.features.generated.resources.logbook_screen_empty_ticks_message
import openbeta.features.generated.resources.logbook_screen_subtitle_last_tick
import openbeta.features.generated.resources.logbook_screen_title
import openbeta.features.generated.resources.logbook_screen_user_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LogbookScreen(uiState: LogbookUiState) {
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
        uiState = uiState,
      )
    },
  ) { padding ->
    when (val content = uiState.content) {
      LogbookContent.Loading -> Loading()
      is LogbookContent.Loaded -> TickList(
        modifier = Modifier.padding(top = padding.calculateTopPadding()),
        lazyListState = lazyListState,
        content = content,
        uiState = uiState,
      )
    }
  }
}

@Composable
private fun TopAppBar(
  scrollBehavior: TopAppBarScrollBehavior,
  uiState: LogbookUiState,
) = TopAppBar(
  title = {
    Column(
      modifier = Modifier.animateContentSize(
        animationSpec = spring(),
      ),
    ) {
      Title(username = uiState.username)

      val content = uiState.content
      AnimatedVisibility(
        visible = content is LogbookContent.Loaded && content.lastTickDate != null,
      ) {
        if (content is LogbookContent.Loaded && content.lastTickDate != null) {
          Subtitle(lastTickDate = content.lastTickDate)
        }
      }
    }
  },
  navigationIcon = { BackButton(onClick = { uiState.onAction(BackClick) }) },
  scrollBehavior = scrollBehavior,
)

@Composable
private fun Title(username: String?) {
  val title = if (username != null) {
    stringResource(
      resource = Res.string.logbook_screen_user_title,
      formatArgs = arrayOf(username),
    )
  } else {
    stringResource(Res.string.logbook_screen_title)
  }
  Text(title)
}

@Composable
private fun Subtitle(lastTickDate: Long) {
  Text(
    text = stringResource(
      resource = Res.string.logbook_screen_subtitle_last_tick,
      formatArgs = arrayOf(lastTickDate.toLocalDate().monthDayYearFormat()),
    ),
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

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
private fun Loading(modifier: Modifier = Modifier) = Box(
  modifier = modifier
    .fillMaxSize(),
  contentAlignment = Alignment.Center,
) {
  CircularProgressIndicator()
}

@Composable
private fun TickList(
  lazyListState: LazyListState,
  content: LogbookContent.Loaded,
  uiState: LogbookUiState,
  modifier: Modifier = Modifier,
) = if (content.ticks.itemCount == 0 && content.ticks.loadState.refresh is LoadState.NotLoading) {
  EmptyContent(modifier = modifier)
} else {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    state = lazyListState,
  ) {
    items(
      count = content.ticks.itemCount,
      key = content.ticks.itemKey { it.id },
    ) { index ->
      content.ticks[index]?.let { tick ->
        TickListItem(
          tick = tick,
          isCurrentUser = content.isCurrentUser,
          uiState = uiState,
          modifier = Modifier.animateItem(),
        )
      }
    }
    val loadState = content.ticks.loadState
    if (loadState.refresh is LoadState.Error || loadState.append is LoadState.Error) {
      item("load-error") { LoadError(onRetryClick = { uiState.onAction(RetryClick) }) }
    } else if (loadState.append is LoadState.Loading) {
      item("append-loading") { AppendLoading() }
    }
    item("nav-bar-padding") {
      Spacer(modifier = Modifier.navigationBarsPadding())
    }
  }
}

@Composable
private fun AppendLoading() = Box(
  modifier = Modifier
    .fillMaxWidth()
    .padding(16.dp),
  contentAlignment = Alignment.Center,
) {
  CircularProgressIndicator()
}

@Composable
private fun LoadError(onRetryClick: () -> Unit) = Column(
  modifier = Modifier
    .fillMaxWidth()
    .padding(16.dp),
  horizontalAlignment = Alignment.CenterHorizontally,
) {
  Text(
    text = stringResource(Res.string.common_generic_error_message),
    style = MaterialTheme.typography.bodyMedium,
    textAlign = TextAlign.Center,
  )
  TextButton(onClick = onRetryClick) {
    Text(stringResource(Res.string.common_retry_label))
  }
}

@Composable
private fun TickListItem(
  tick: Tick,
  isCurrentUser: Boolean,
  uiState: LogbookUiState,
  modifier: Modifier = Modifier,
) {
  SwipeToDismissBox(
    modifier = modifier,
    state = rememberSwipeToDismissBoxState(),
    enableDismissFromStartToEnd = false,
    enableDismissFromEndToStart = isCurrentUser,
    onDismiss = { uiState.onAction(DeleteTick(tick)) },
    backgroundContent = { SwipeToDismissBackground() },
  ) {
    ListItem(
      modifier = Modifier.clickable { uiState.onAction(TickClick(tick)) },
      overlineContent = { TickListItemOverlineContent(tick.path) },
      supportingContent = { TickListItemSupportingContent(tick) },
      trailingContent = {
        if (isCurrentUser) {
          EditButton(
            tick = tick,
            uiState = uiState,
          )
        }
      },
    ) {
      Text(tick.name)
    }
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
private fun TickListItemOverlineContent(path: List<String>) {
  if (path.isEmpty()) return

  Text(path.joinToString(" / "))
}

@Composable
private fun TickListItemSupportingContent(tick: Tick) {
  val dateString = tick.dateClimbed.toLocalDate().monthDayYearFormat()
  val styleString = tick.style?.displayName?.let { stringResource(it) }
  val attemptString = tick.attemptType?.displayName?.let { stringResource(it) }
  val styleAttemptString = listOfNotNull(styleString, attemptString).joinToString(" - ")
  val styleAndGradeString = listOfNotNull(styleAttemptString, tick.grade)
    .filter { it.isNotBlank() }
    .joinToString(" • ")
  val notes = tick.notes.takeIf { it.isNotBlank() }

  val supportingText = buildAnnotatedString {
    bold {
      append(dateString)
      append(" • ")
      append(styleAndGradeString)
    }
    notes?.let {
      appendLine()
      append(notes)
    }
  }
  Text(supportingText)
}

@Composable
private fun EditButton(
  tick: Tick,
  uiState: LogbookUiState,
) {
  IconButton(
    onClick = { uiState.onAction(EditTickClick(tick)) },
  ) {
    Icon(
      imageVector = Icons.Filled.Edit,
      contentDescription = null,
    )
  }
}

@Composable
private fun EmptyContent(modifier: Modifier = Modifier) = Column(
  modifier = modifier
    .fillMaxSize()
    .padding(16.dp),
  horizontalAlignment = Alignment.CenterHorizontally,
  verticalArrangement = Arrangement.Center,
) {
  Icon(
    modifier = Modifier.size(64.dp)
      .padding(bottom = 16.dp),
    imageVector = Icons.Outlined.Book,
    contentDescription = null,
  )
  Text(
    modifier = Modifier.fillMaxWidth()
      .wrapContentHeight(),
    text = stringResource(Res.string.logbook_screen_empty_ticks_header),
    style = MaterialTheme.typography.headlineSmall,
    textAlign = TextAlign.Center,
  )
  val messageString = buildAnnotatedString {
    append(stringResource(Res.string.logbook_screen_empty_ticks_message))

    append(" ")

    val openBetaUrl = stringResource(Res.string.common_urls_open_beta)
    val openBetaUrlNoScheme = stringResource(Res.string.common_urls_open_beta_no_scheme)
    underline {
      url(openBetaUrl) {
        append(openBetaUrlNoScheme)
      }
      append(".")
    }
  }
  Text(
    modifier = Modifier.padding(horizontal = 16.dp),
    text = messageString,
    style = MaterialTheme.typography.bodyMedium,
    textAlign = TextAlign.Center,
  )
}

@PreviewLightDark
@Composable
private fun LogbookScreenPreview(
  @PreviewParameter(LogbookPreviewParameterProvider::class)
  uiState: LogbookUiState,
) = OpenBetaTheme {
  LogbookScreen(uiState = uiState)
}

@PreviewLightDark
@Composable
private fun LogbookScreenEmptyPreview() = OpenBetaTheme {
  val ticks = MutableStateFlow(PagingData.empty<Tick>())
    .collectAsLazyPagingItems()

  LogbookScreen(
    uiState = LogbookUiState(
      username = null,
      content = LogbookContent.Loaded(
        isCurrentUser = true,
        ticks = ticks,
        lastTickDate = null,
      ),
      onAction = {},
    ),
  )
}

@PreviewLightDark
@Composable
private fun LogbookScreenTicksPreview() = OpenBetaTheme {
  val ticks = MutableStateFlow(PagingData.from(logbookPreviewTicks))
    .collectAsLazyPagingItems()

  LogbookScreen(
    uiState = LogbookUiState(
      username = "madam honda",
      content = LogbookContent.Loaded(
        isCurrentUser = true,
        ticks = ticks,
        lastTickDate = logbookPreviewTicks.first().dateClimbed,
      ),
      onAction = {},
    ),
  )
}
