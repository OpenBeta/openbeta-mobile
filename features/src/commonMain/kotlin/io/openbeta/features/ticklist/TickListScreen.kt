package io.openbeta.features.ticklist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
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
import io.openbeta.features.ticklist.TickListUiAction.OwnTicksFilterClick
import io.openbeta.features.ticklist.TickListUiAction.RetryClick
import io.openbeta.features.ticklist.TickListUiAction.UserClick
import io.openbeta.ui.common.compose.bold
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthDayYearFormat
import io.openbeta.util.common.date.toLocalDate
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.tick_list_screen_empty_ticks_header
import openbeta.features.generated.resources.tick_list_screen_empty_ticks_message
import openbeta.features.generated.resources.tick_list_screen_own_ticks_empty_message
import openbeta.features.generated.resources.tick_list_screen_own_ticks_filter_text
import openbeta.features.generated.resources.tick_list_screen_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TickListScreen(uiState: TickListUiState) {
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
        onBackClick = { uiState.onAction(BackClick) },
      )
    },
  ) { padding ->
    when (val content = uiState.content) {
      TickListContent.Loading -> Loading()
      is TickListContent.Loaded -> LogBookContent(
        modifier = Modifier.padding(top = padding.calculateTopPadding()),
        lazyListState = lazyListState,
        content = content,
        uiState = uiState,
      )

      TickListContent.NetworkError -> NetworkError(uiState = uiState)
      TickListContent.UnknownError -> UnknownError(uiState = uiState)
    }
  }
}

@Composable
private fun TopAppBar(
  scrollBehavior: TopAppBarScrollBehavior,
  onBackClick: () -> Unit,
) = TopAppBar(
  title = { Text(stringResource(Res.string.tick_list_screen_title)) },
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
  content: TickListContent.Loaded,
  uiState: TickListUiState,
  modifier: Modifier = Modifier,
) = Column(modifier = modifier.fillMaxSize()) {
  if (content.ownTicksFilterVisible) {
    OwnTicksFilter(
      selected = content.ownTicksFilterSelected,
      onClick = { uiState.onAction(OwnTicksFilterClick) },
    )
  }
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    state = lazyListState,
  ) {
    if (content.ticks.isEmpty()) {
      item("empty") {
        EmptyContent(
          modifier = Modifier.fillParentMaxSize(),
          ownTicksFilterSelected = content.ownTicksFilterSelected,
        )
      }
    } else {
      items(
        items = content.ticks,
        key = { it.id },
      ) { item ->
        TickListItem(
          tick = item,
          uiState = uiState,
        )
      }
      item("nav-bar-padding") {
        Spacer(modifier = Modifier.navigationBarsPadding())
      }
    }
  }
}

@Composable
private fun OwnTicksFilter(
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier
    .fillMaxWidth()
    .toggleable(
      value = selected,
      role = Role.Checkbox,
      onValueChange = { onClick() },
    )
    .padding(
      horizontal = 16.dp,
      vertical = 12.dp,
    ),
  horizontalArrangement = Arrangement.spacedBy(12.dp),
  verticalAlignment = Alignment.CenterVertically,
) {
  Checkbox(
    checked = selected,
    onCheckedChange = null,
  )
  Text(stringResource(Res.string.tick_list_screen_own_ticks_filter_text))
}

@Composable
private fun TickListItem(
  tick: Tick,
  uiState: TickListUiState,
) = ListItem(
  leadingContent = {
    ProfileImage(
      tick = tick,
      uiState = uiState,
    )
  },
  supportingContent = { TickListItemSupportingContent(tick) },
) {
  Text(tick.userDisplayName ?: tick.username)
}

@Composable
private fun ProfileImage(
  tick: Tick,
  uiState: TickListUiState,
  modifier: Modifier = Modifier,
) {
  val defaultProfileImagePainter = rememberVectorPainter(Icons.Filled.AccountCircle)
  val profileImageRequest = ImageRequest.Builder(LocalPlatformContext.current)
    .data(tick.userAvatar)
    .crossfade(true)
    .build()

  AsyncImage(
    modifier = modifier
      .clickable { uiState.onAction(UserClick(tick)) }
      .size(48.dp)
      .clip(CircleShape),
    model = profileImageRequest,
    contentScale = ContentScale.Crop,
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
private fun EmptyContent(
  ownTicksFilterSelected: Boolean,
  modifier: Modifier = Modifier,
) = Column(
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
    text = stringResource(
      if (ownTicksFilterSelected) {
        Res.string.tick_list_screen_own_ticks_empty_message
      } else {
        Res.string.tick_list_screen_empty_ticks_message
      },
    ),
    style = MaterialTheme.typography.bodyMedium,
    textAlign = TextAlign.Center,
  )
}

@Composable
private fun NetworkError(
  uiState: TickListUiState,
  modifier: Modifier = Modifier,
) {
  ErrorPlaceholder(
    modifier = modifier.fillMaxSize(),
    image = Icons.Rounded.WifiOff,
    message = stringResource(Res.string.common_network_error_message),
    showRetry = true,
    onRetryClick = { uiState.onAction(RetryClick) },
  )
}

@Composable
private fun UnknownError(
  uiState: TickListUiState,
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
private fun TickListScreenPreview(
  @PreviewParameter(TickListPreviewParameterProvider::class)
  uiState: TickListUiState,
) = OpenBetaTheme {
  TickListScreen(uiState = uiState)
}
