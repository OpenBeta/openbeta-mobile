package io.openbeta.features.climb

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Type
import io.openbeta.data.media.Image
import io.openbeta.features.climb.ClimbUiAction.AddImageClick
import io.openbeta.features.climb.ClimbUiAction.BackClick
import io.openbeta.features.climb.ClimbUiAction.BookmarkClick
import io.openbeta.features.climb.ClimbUiAction.EditDescriptionClick
import io.openbeta.features.climb.ClimbUiAction.EditLocationClick
import io.openbeta.features.climb.ClimbUiAction.EditProtectionClick
import io.openbeta.features.climb.ClimbUiAction.ImageClick
import io.openbeta.features.climb.ClimbUiAction.LocationClick
import io.openbeta.features.climb.ClimbUiAction.PathSectionClick
import io.openbeta.features.climb.ClimbUiAction.RetryClick
import io.openbeta.features.climb.ClimbUiAction.ShareClick
import io.openbeta.features.climb.ClimbUiAction.ShowAllImagesClick
import io.openbeta.features.climb.ClimbUiAction.TickClick
import io.openbeta.features.climb.ClimbUiAction.ViewTicksClick
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.features.common.ImageCarousel
import io.openbeta.features.common.MarkdownView
import io.openbeta.features.common.MetadataCard
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.automirrored.filled.ListAlt
import io.openbeta.features.common.icons.automirrored.filled.PlaylistAddCheck
import io.openbeta.features.common.icons.filled.Bookmark
import io.openbeta.features.common.icons.filled.BookmarkBorder
import io.openbeta.features.common.icons.filled.Edit
import io.openbeta.features.common.icons.filled.Share
import io.openbeta.features.common.icons.rounded.Warning
import io.openbeta.features.common.icons.rounded.WifiOff
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.compose.bold
import io.openbeta.ui.common.compose.clickable
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthYearFormat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_screen_description_header
import openbeta.features.generated.resources.climb_screen_description_placeholder_signed_in
import openbeta.features.generated.resources.climb_screen_description_placeholder_signed_out
import openbeta.features.generated.resources.climb_screen_location_header
import openbeta.features.generated.resources.climb_screen_location_placeholder_signed_in
import openbeta.features.generated.resources.climb_screen_location_placeholder_signed_out
import openbeta.features.generated.resources.climb_screen_protection_header
import openbeta.features.generated.resources.climb_screen_protection_placeholder_signed_in
import openbeta.features.generated.resources.climb_screen_protection_placeholder_signed_out
import openbeta.features.generated.resources.climb_screen_show_all_images_button_label
import openbeta.features.generated.resources.climb_types
import openbeta.features.generated.resources.common_bookmark_button_label
import openbeta.features.generated.resources.common_bookmarked_button_label
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.common_share_button_label
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val MIN_GALLERY_IMAGE = 6

@Serializable
data class ClimbScreen(
  private val id: String,
  private val name: String = "",
  private val path: List<String> = emptyList(),
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<ClimbViewModel> {
      parametersOf(
        ClimbScreenArgs(
          id = id,
          name = name,
          path = path,
        ),
      )
    }

    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val images = viewModel.images.collectAsLazyPagingItems()

    val onUiAction = viewModel::onUiAction
    ClimbScreenScaffold(
      scrollable = viewState is ClimbViewState.Content,
      path = viewState.path,
      name = viewState.name,
      onBackClick = { onUiAction(BackClick) },
      onPathSectionClick = { onUiAction(PathSectionClick(it)) },
    ) {
      when (val currentViewState = viewState) {
        is ClimbViewState.Content -> Content(
          viewState = currentViewState,
          images = images,
          onUiAction = onUiAction,
        )

        is ClimbViewState.Loading -> Loading()
        is ClimbViewState.NetworkError -> NetworkError(onUiAction = onUiAction)
        is ClimbViewState.UnknownError -> UnknownError(onUiAction = onUiAction)
      }
    }
  }
}

@Composable
internal fun ClimbScreenScaffold(
  scrollable: Boolean,
  path: List<String>,
  name: String,
  onBackClick: () -> Unit,
  onPathSectionClick: (String) -> Unit,
  content: @Composable () -> Unit,
) {
  val contentScrollState = rememberScrollState()
  val topAppBarState = rememberTopAppBarState()
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
    state = topAppBarState,
    canScroll = {
      topAppBarState.collapsedFraction > 0 ||
        contentScrollState.canScrollBackward ||
        contentScrollState.canScrollForward
    },
  )

  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = { TopAppBar(scrollBehavior = scrollBehavior, onBackClick = onBackClick) },
  ) { padding ->
    Column(modifier = if (scrollable) Modifier.verticalScroll(contentScrollState) else Modifier) {
      Path(
        modifier = Modifier
          .fillMaxWidth()
          .padding(
            top = padding.calculateTopPadding(),
            start = 16.dp,
            end = 16.dp,
          ),
        path = path,
        onPathSectionClick = onPathSectionClick,
      )

      Text(
        modifier = Modifier
          .padding(horizontal = 16.dp),
        text = name,
        style = MaterialTheme.typography.headlineMedium,
      )

      content()
    }
  }
}

@Composable
internal fun Loading(modifier: Modifier = Modifier) = Box(
  modifier = modifier
    .fillMaxSize(),
  contentAlignment = Alignment.Center,
) {
  CircularProgressIndicator()
}

@Composable
internal fun Content(
  viewState: ClimbViewState.Content,
  images: LazyPagingItems<Image>,
  onUiAction: (ClimbUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier.fillMaxWidth()
    .wrapContentHeight()
    .navigationBarsPadding(),
) {
  val climb = viewState.climb
  val typeNames = stringArrayResource(Res.array.climb_types)
  val types = climb.types.joinToString(", ") { typeNames[it.ordinal] }
  val subtitle = listOfNotNull(climb.grade, types).joinToString(" • ")

  if (subtitle.isNotEmpty()) {
    Text(
      modifier = Modifier.padding(
        start = 16.dp,
      ),
      text = subtitle,
      style = MaterialTheme.typography.titleLarge,
    )
  }

  ImageCarousel(
    modifier = Modifier
      .fillMaxWidth()
      .height(250.dp)
      .padding(
        top = 16.dp,
        start = 16.dp,
        end = 16.dp,
      ),
    images = images,
    shouldDisplayTags = false,
    canAddImage = viewState.canAddImage,
    onImageClick = { onUiAction(ImageClick(it)) },
    onAddImageClick = { onUiAction(AddImageClick) },
  )

  Row(
    modifier = Modifier.fillMaxWidth()
      .wrapContentHeight()
      .padding(
        start = 16.dp,
        end = 8.dp,
      ),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    val isBoulder = climb.types.contains(Type.BOULDERING)
    MetadataCard(
      modifier = Modifier
        .fillMaxWidth(.75f)
        .wrapContentHeight()
        .padding(top = 16.dp),
      isBoulder = isBoulder,
      height = climb.length,
      location = climb.location,
      firstAscent = climb.fa,
      createdAt = climb.metadata.createdAt?.monthYearFormat(),
      updatedAt = climb.metadata.updatedAt?.monthYearFormat(),
      onLocationClick = { onUiAction(LocationClick) },
    )

    if (images.itemCount < MIN_GALLERY_IMAGE) return@Row

    TextButton(
      onClick = { onUiAction(ShowAllImagesClick) },
    ) {
      Text(
        text = stringResource(Res.string.climb_screen_show_all_images_button_label),
      )
    }
  }

  ButtonRow(
    modifier = Modifier.wrapContentSize()
      .padding(top = 8.dp),
    isBookmarked = viewState.isBookmarked,
    isUserLoggedIn = viewState.isUserLoggedIn,
    onUiAction = onUiAction,
  )

  Description(
    modifier = Modifier
      .fillMaxWidth()
      .padding(
        top = 8.dp,
        start = 16.dp,
        end = 16.dp,
      ),
    text = climb.description.general,
    canEdit = viewState.canEdit,
    onUiAction = onUiAction,
  )

  Location(
    modifier = Modifier
      .fillMaxWidth()
      .padding(
        top = 8.dp,
        start = 16.dp,
        end = 16.dp,
      ),
    text = climb.description.location,
    canEdit = viewState.canEdit,
    onUiAction = onUiAction,
  )

  Protection(
    modifier = Modifier
      .fillMaxWidth()
      .padding(
        top = 8.dp,
        start = 16.dp,
        end = 16.dp,
      ),
    text = climb.description.protection,
    canEdit = viewState.canEdit,
    onUiAction = onUiAction,
  )
}

@Composable
private fun NavigationButton(onClick: () -> Unit) = IconButton(
  onClick = onClick,
) {
  Icon(
    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
    contentDescription = null,
  )
}

@Composable
private fun TopAppBar(
  scrollBehavior: TopAppBarScrollBehavior,
  onBackClick: () -> Unit,
) = TopAppBar(
  title = { },
  navigationIcon = {
    NavigationButton(
      onClick = { onBackClick() },
    )
  },
  scrollBehavior = scrollBehavior,
)

@Composable
private fun Path(
  path: List<String>,
  onPathSectionClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  // The path should never be empty except when clicking an image tag. Tags don't yet have a path.
  if (path.isEmpty()) return

  val pathString = buildAnnotatedString {
    path.dropLast(1).forEach { pathSection ->
      clickable(
        tag = pathSection,
        onClick = { onPathSectionClick(pathSection) },
      ) {
        append(pathSection)
      }
      append(" / ")
    }
    bold {
      clickable(
        tag = path.last(),
        onClick = { onPathSectionClick(path.last()) },
      ) {
        append(path.last())
      }
    }
  }
  Text(
    modifier = modifier,
    text = pathString,
    style = MaterialTheme.typography.bodyLarge,
  )
}

@Composable
private fun ButtonRow(
  isBookmarked: Boolean,
  isUserLoggedIn: Boolean,
  onUiAction: (ClimbUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier,
    contentPadding = PaddingValues(
      horizontal = 16.dp,
    ),
    horizontalArrangement = spacedBy(8.dp),
  ) {
    item {
      ViewTicksButton(
        onClick = { onUiAction(ViewTicksClick) },
      )
    }
    if (isUserLoggedIn) {
      item {
        TickButton(
          onClick = { onUiAction(TickClick) },
        )
      }
    }
    item {
      BookmarkButton(
        isBookmarked = isBookmarked,
        onClick = { onUiAction(BookmarkClick) },
      )
    }
    item {
      ShareButton(
        onClick = { onUiAction(ShareClick) },
      )
    }
  }
}

@Composable
private fun TickButton(onClick: () -> Unit) = AssistChip(
  onClick = { onClick() },
  leadingIcon = {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.PlaylistAddCheck,
      contentDescription = null,
    )
  },
  label = { Text("Tick") },
)

@Composable
private fun ViewTicksButton(onClick: () -> Unit) = AssistChip(
  onClick = { onClick() },
  leadingIcon = {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ListAlt,
      contentDescription = null,
    )
  },
  label = { Text("View ticks") },
)

@Composable
private fun BookmarkButton(
  isBookmarked: Boolean,
  onClick: () -> Unit,
) = AssistChip(
  modifier = Modifier.animateContentSize(),
  onClick = { onClick() },
  leadingIcon = {
    AnimatedVisibility(
      visible = isBookmarked,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Icon(
        imageVector = Icons.Filled.Bookmark,
        contentDescription = null,
      )
    }
    AnimatedVisibility(
      visible = !isBookmarked,
      exit = fadeOut(),
      enter = fadeIn(),
    ) {
      Icon(
        imageVector = Icons.Filled.BookmarkBorder,
        contentDescription = null,
      )
    }
  },
  label = {
    val label = if (isBookmarked) Res.string.common_bookmarked_button_label else Res.string.common_bookmark_button_label
    Text(stringResource(label))
  },
)

@Composable
private fun ShareButton(onClick: () -> Unit) = AssistChip(
  onClick = { onClick() },
  leadingIcon = {
    Icon(
      imageVector = Icons.Filled.Share,
      contentDescription = null,
    )
  },
  label = { Text(stringResource(Res.string.common_share_button_label)) },
)

@Composable
private fun Description(
  text: String,
  canEdit: Boolean,
  onUiAction: (ClimbUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
) {
  Row(
    modifier = Modifier.fillMaxWidth()
      .wrapContentHeight(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Bottom,
  ) {
    DescriptionHeader(modifier = Modifier.padding(vertical = 8.dp))

    if (canEdit) {
      IconButton(
        onClick = { onUiAction(EditDescriptionClick) },
      ) {
        Icon(
          imageVector = Icons.Default.Edit,
          contentDescription = null,
        )
      }
    }
  }

  if (text.isNotBlank()) {
    MarkdownView(text)
  } else {
    DescriptionPlaceholder(canEdit = canEdit)
  }
}

@Composable
private fun Location(
  text: String,
  canEdit: Boolean,
  onUiAction: (ClimbUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
) {
  Row(
    modifier = Modifier.fillMaxWidth()
      .wrapContentHeight(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Bottom,
  ) {
    LocationHeader(modifier = Modifier.padding(vertical = 8.dp))

    if (canEdit) {
      IconButton(
        onClick = { onUiAction(EditLocationClick) },
      ) {
        Icon(
          imageVector = Icons.Default.Edit,
          contentDescription = null,
        )
      }
    }
  }

  if (text.isNotBlank()) {
    MarkdownView(text)
  } else {
    LocationPlaceholder(canEdit = canEdit)
  }
}

@Composable
private fun Protection(
  text: String,
  canEdit: Boolean,
  onUiAction: (ClimbUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
) {
  Row(
    modifier = Modifier.fillMaxWidth()
      .wrapContentHeight(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Bottom,
  ) {
    ProtectionHeader(modifier = Modifier.padding(vertical = 8.dp))

    if (canEdit) {
      IconButton(
        onClick = { onUiAction(EditProtectionClick) },
      ) {
        Icon(
          imageVector = Icons.Default.Edit,
          contentDescription = null,
        )
      }
    }
  }

  if (text.isNotBlank()) {
    MarkdownView(text)
  } else {
    ProtectionPlaceholder(canEdit = canEdit)
  }
}

@Composable
private fun DescriptionHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.climb_screen_description_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun LocationHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.climb_screen_location_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun LocationPlaceholder(canEdit: Boolean) = Text(
  text = if (canEdit) {
    stringResource(Res.string.climb_screen_location_placeholder_signed_in)
  } else {
    stringResource(Res.string.climb_screen_location_placeholder_signed_out)
  },
  style = MaterialTheme.typography.bodyMedium,
)

@Composable
private fun ProtectionHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.climb_screen_protection_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun ProtectionPlaceholder(canEdit: Boolean) = Text(
  text = if (canEdit) {
    stringResource(Res.string.climb_screen_protection_placeholder_signed_in)
  } else {
    stringResource(Res.string.climb_screen_protection_placeholder_signed_out)
  },
  style = MaterialTheme.typography.bodyMedium,
)

@Composable
private fun DescriptionPlaceholder(canEdit: Boolean) = Text(
  text = if (canEdit) {
    stringResource(Res.string.climb_screen_description_placeholder_signed_in)
  } else {
    stringResource(Res.string.climb_screen_description_placeholder_signed_out)
  },
  style = MaterialTheme.typography.bodyMedium,
)

@Composable
private fun NetworkError(
  modifier: Modifier = Modifier,
  onUiAction: (ClimbUiAction) -> Unit,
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
  onUiAction: (ClimbUiAction) -> Unit,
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
private fun LoadingPreview(
  @PreviewParameter(ClimbPreviewParameterProvider::class) climb: Climb,
) = OpenBetaTheme {
  Surface {
    ClimbScreenScaffold(
      scrollable = false,
      path = climb.pathTokens,
      name = climb.name,
      onBackClick = {},
      onPathSectionClick = {},
    ) {
      Loading()
    }
  }
}

@PreviewLightDark
@Composable
private fun ClimbScreenPreview(
  @PreviewParameter(ClimbPreviewParameterProvider::class) climb: Climb,
) = OpenBetaTheme {
  val images = MutableStateFlow(PagingData.empty<Image>())
    .collectAsLazyPagingItems()

  Surface {
    ClimbScreenScaffold(
      scrollable = false,
      path = climb.pathTokens,
      name = climb.name,
      onBackClick = {},
      onPathSectionClick = {},
    ) {
      Content(
        viewState = ClimbViewState.Content(
          climb = climb,
          isBookmarked = false,
          isUserLoggedIn = true,
          canEdit = true,
        ),
        images = images,
        onUiAction = {},
      )
    }
  }
}
