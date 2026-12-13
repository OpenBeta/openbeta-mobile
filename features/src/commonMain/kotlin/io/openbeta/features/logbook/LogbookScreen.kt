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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.tick.Tick
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.filled.Delete
import io.openbeta.features.common.icons.filled.Edit
import io.openbeta.features.common.icons.outlined.Book
import io.openbeta.features.common.icons.rounded.Warning
import io.openbeta.features.common.icons.rounded.WifiOff
import io.openbeta.features.logbook.LogbookUiAction.BackClick
import io.openbeta.features.logbook.LogbookUiAction.DeleteTick
import io.openbeta.features.logbook.LogbookUiAction.EditTickClick
import io.openbeta.features.logbook.LogbookUiAction.RetryClick
import io.openbeta.features.logbook.LogbookUiAction.TickClick
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.compose.bold
import io.openbeta.ui.common.compose.underline
import io.openbeta.ui.common.compose.url
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthDayYearFormat
import io.openbeta.util.common.date.toLocalDate
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.common_urls_open_beta
import openbeta.features.generated.resources.common_urls_open_beta_no_scheme
import openbeta.features.generated.resources.logbook_screen_empty_ticks_header
import openbeta.features.generated.resources.logbook_screen_empty_ticks_message
import openbeta.features.generated.resources.logbook_screen_subtitle_last_tick
import openbeta.features.generated.resources.logbook_screen_subtitle_tick_count
import openbeta.features.generated.resources.logbook_screen_title
import openbeta.features.generated.resources.logbook_screen_user_title
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data class LogbookScreen(
  private val userId: String,
  private val username: String? = null,
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<LogbookViewModel> { parametersOf(userId, username) }
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    LogbookScaffold(
      viewState = viewState,
      onUiAction = viewModel::onUiAction,
    )
  }
}

@Composable
internal fun LogbookScaffold(
  viewState: LogbookViewState,
  onUiAction: (LogbookUiAction) -> Unit,
) {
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
        viewState = viewState,
        onUiAction = onUiAction,
      )
    },
  ) { padding ->
    when (viewState) {
      is LogbookViewState.Loading -> Loading()
      is LogbookViewState.Content -> LogBookContent(
        modifier = Modifier.padding(top = padding.calculateTopPadding()),
        lazyListState = lazyListState,
        viewState = viewState,
        onUiAction = onUiAction,
      )

      is LogbookViewState.NetworkError -> NetworkError(onUiAction = onUiAction)
      is LogbookViewState.UnknownError -> UnknownError(onUiAction = onUiAction)
    }
  }
}

@Composable
private fun TopAppBar(
  scrollBehavior: TopAppBarScrollBehavior,
  viewState: LogbookViewState,
  onUiAction: (LogbookUiAction) -> Unit,
) = TopAppBar(
  title = {
    Column(
      modifier = Modifier.animateContentSize(
        animationSpec = spring(),
      ),
    ) {
      Title(username = viewState.username)

      AnimatedVisibility(
        visible = viewState is LogbookViewState.Content && viewState.ticks.isNotEmpty(),
      ) {
        if (viewState is LogbookViewState.Content) {
          Subtitle(viewState = viewState)
        }
      }
    }
  },
  navigationIcon = { BackButton(onUiAction = onUiAction) },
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
private fun Subtitle(viewState: LogbookViewState.Content) {
  val subtitleText = buildString {
    append(
      pluralStringResource(
        resource = Res.plurals.logbook_screen_subtitle_tick_count,
        quantity = viewState.totalTicks,
        formatArgs = arrayOf(viewState.totalTicks),
      ),
    )

    viewState.lastTickDate?.let { date ->
      append(" • ")
      append(
        stringResource(
          resource = Res.string.logbook_screen_subtitle_last_tick,
          formatArgs = arrayOf(date.toLocalDate().monthDayYearFormat()),
        ),
      )
    }
  }
  Text(
    text = subtitleText,
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

@Composable
private fun BackButton(onUiAction: (LogbookUiAction) -> Unit) {
  IconButton(
    onClick = { onUiAction(BackClick) },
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
private fun LogBookContent(
  lazyListState: LazyListState,
  viewState: LogbookViewState.Content,
  onUiAction: (LogbookUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = if (viewState.ticks.isEmpty()) {
  EmptyContent(modifier = modifier)
} else {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    state = lazyListState,
  ) {
    items(
      items = viewState.ticks,
      key = { it.id },
    ) { tick ->
      TickListItem(
        tick = tick,
        isCurrentUser = viewState.isCurrentUser,
        modifier = Modifier.animateItem(),
        onUiAction = onUiAction,
      )
    }
    item("nav-bar-padding") {
      Spacer(modifier = Modifier.navigationBarsPadding())
    }
  }
}

@Composable
private fun TickListItem(
  tick: Tick,
  isCurrentUser: Boolean,
  modifier: Modifier = Modifier,
  onUiAction: (LogbookUiAction) -> Unit,
) {
  SwipeToDismissBox(
    modifier = modifier,
    state = rememberSwipeToDismissBoxState(),
    enableDismissFromStartToEnd = false,
    enableDismissFromEndToStart = isCurrentUser,
    onDismiss = { onUiAction(DeleteTick(tick)) },
    backgroundContent = { SwipeToDismissBackground() },
  ) {
    ListItem(
      modifier = Modifier.clickable { onUiAction(TickClick(tick)) },
      overlineContent = { TickListItemOverlineContent(tick.path) },
      supportingContent = { TickListItemSupportingContent(tick) },
      trailingContent = {
        if (isCurrentUser) {
          EditButton(tick = tick, onUiAction = onUiAction)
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
  onUiAction: (LogbookUiAction) -> Unit,
) {
  IconButton(
    onClick = { onUiAction(EditTickClick(tick)) },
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

@Composable
private fun NetworkError(
  modifier: Modifier = Modifier,
  onUiAction: (LogbookUiAction) -> Unit,
) {
  ErrorPlaceholder(
    modifier = modifier.fillMaxSize(),
    image = Icons.Rounded.WifiOff,
    message = stringResource(Res.string.common_network_error_message),
    showRetry = true,
    onRetryClick = { onUiAction(RetryClick) },
  )
}

@Composable
private fun UnknownError(
  modifier: Modifier = Modifier,
  onUiAction: (LogbookUiAction) -> Unit,
) {
  ErrorPlaceholder(
    modifier = modifier.fillMaxSize(),
    image = Icons.Rounded.Warning,
    message = stringResource(Res.string.common_generic_error_message),
    showRetry = true,
    onRetryClick = { onUiAction(RetryClick) },
  )
}

@PreviewLightDark
@Composable
private fun LogbookScreenPreview(
  @PreviewParameter(LogbookPreviewParameterProvider::class)
  viewState: LogbookViewState,
) = OpenBetaTheme {
  LogbookScaffold(viewState = viewState, onUiAction = {})
}
