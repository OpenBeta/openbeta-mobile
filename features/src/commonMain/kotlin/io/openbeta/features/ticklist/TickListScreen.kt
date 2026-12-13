package io.openbeta.features.ticklist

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.openbeta.data.tick.Tick
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.automirrored.filled.ListAlt
import io.openbeta.features.common.icons.filled.AccountCircle
import io.openbeta.features.common.icons.rounded.Warning
import io.openbeta.features.common.icons.rounded.WifiOff
import io.openbeta.features.ticklist.TickListUiAction.BackClick
import io.openbeta.features.ticklist.TickListUiAction.RetryClick
import io.openbeta.features.ticklist.TickListUiAction.UserClick
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.compose.bold
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthDayYearFormat
import io.openbeta.util.common.date.toLocalDate
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.tick_list_screen_empty_ticks_header
import openbeta.features.generated.resources.tick_list_screen_empty_ticks_message
import openbeta.features.generated.resources.tick_list_screen_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data class TickListScreen(
  private val climbId: String,
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<TickListViewModel> { parametersOf(climbId) }
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    TickListScaffold(
      viewState = viewState,
      onUiAction = viewModel::onUiAction,
    )
  }
}

@Composable
internal fun TickListScaffold(
  viewState: TickListViewState,
  onUiAction: (TickListUiAction) -> Unit,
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
        onUiAction = onUiAction,
      )
    },
  ) { padding ->
    when (viewState) {
      TickListViewState.Loading -> Loading()
      is TickListViewState.Content -> LogBookContent(
        modifier = Modifier.padding(top = padding.calculateTopPadding()),
        lazyListState = lazyListState,
        viewState = viewState,
        onUiAction = onUiAction,
      )

      TickListViewState.NetworkError -> NetworkError(onUiAction = onUiAction)
      TickListViewState.UnknownError -> UnknownError(onUiAction = onUiAction)
    }
  }
}

@Composable
private fun TopAppBar(
  scrollBehavior: TopAppBarScrollBehavior,
  onUiAction: (TickListUiAction) -> Unit,
) = TopAppBar(
  title = { Text(stringResource(Res.string.tick_list_screen_title)) },
  navigationIcon = { BackButton(onUiAction = onUiAction) },
  scrollBehavior = scrollBehavior,
)

@Composable
private fun BackButton(onUiAction: (TickListUiAction) -> Unit) {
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
  viewState: TickListViewState.Content,
  onUiAction: (TickListUiAction) -> Unit,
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
    ) { item ->
      TickListItem(
        tick = item,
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
  onUiAction: (TickListUiAction) -> Unit,
) = ListItem(
  leadingContent = {
    ProfileImage(
      url = tick.userAvatar,
      userId = tick.userId,
      onUiAction = onUiAction,
    )
  },
  supportingContent = { TickListItemSupportingContent(tick) },
) {
  Text(tick.userName)
}

@Composable
private fun ProfileImage(
  userId: String,
  url: String?,
  onUiAction: (TickListUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  val defaultProfileImagePainter = rememberVectorPainter(Icons.Filled.AccountCircle)
  val profileImageRequest = ImageRequest.Builder(LocalPlatformContext.current)
    .data(url)
    .crossfade(true)
    .build()

  AsyncImage(
    modifier = modifier
      .clickable { onUiAction(UserClick(userId)) }
      .size(48.dp)
      .clip(CircleShape),
    model = profileImageRequest,
    contentScale = ContentScale.Fit,
    contentDescription = null,
    placeholder = defaultProfileImagePainter,
    fallback = defaultProfileImagePainter,
    error = defaultProfileImagePainter,
  )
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
    notes?.let { notes ->
      appendLine()
      append(notes)
    }
  }
  Text(supportingText)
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
    imageVector = Icons.AutoMirrored.Filled.ListAlt,
    contentDescription = null,
  )
  Text(
    modifier = Modifier.fillMaxWidth()
      .wrapContentHeight(),
    text = stringResource(Res.string.tick_list_screen_empty_ticks_header),
    style = MaterialTheme.typography.headlineSmall,
    textAlign = TextAlign.Center,
  )
  Text(
    modifier = Modifier.padding(horizontal = 16.dp),
    text = stringResource(Res.string.tick_list_screen_empty_ticks_message),
    style = MaterialTheme.typography.bodyMedium,
    textAlign = TextAlign.Center,
  )
}

@Composable
private fun NetworkError(
  modifier: Modifier = Modifier,
  onUiAction: (TickListUiAction) -> Unit,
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
  onUiAction: (TickListUiAction) -> Unit,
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
private fun TickListScreenPreview(
  @PreviewParameter(TickListPreviewParameterProvider::class)
  viewState: TickListViewState,
) = OpenBetaTheme {
  TickListScaffold(viewState = viewState, onUiAction = {})
}
