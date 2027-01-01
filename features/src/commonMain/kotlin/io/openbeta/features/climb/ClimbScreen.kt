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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Pitch
import io.openbeta.data.climb.Type
import io.openbeta.data.media.Image
import io.openbeta.data.settings.LengthUnit
import io.openbeta.features.climb.ClimbUiAction.AddImageClick
import io.openbeta.features.climb.ClimbUiAction.BackClick
import io.openbeta.features.climb.ClimbUiAction.BookmarkClick
import io.openbeta.features.climb.ClimbUiAction.EditClick
import io.openbeta.features.climb.ClimbUiAction.EditDescriptionClick
import io.openbeta.features.climb.ClimbUiAction.EditLocationClick
import io.openbeta.features.climb.ClimbUiAction.EditProtectionClick
import io.openbeta.features.climb.ClimbUiAction.ImageClick
import io.openbeta.features.climb.ClimbUiAction.LocationClick
import io.openbeta.features.climb.ClimbUiAction.PathSectionClick
import io.openbeta.features.climb.ClimbUiAction.RateClick
import io.openbeta.features.climb.ClimbUiAction.RetryClick
import io.openbeta.features.climb.ClimbUiAction.ShareClick
import io.openbeta.features.climb.ClimbUiAction.ShowAllImagesClick
import io.openbeta.features.climb.ClimbUiAction.TickClick
import io.openbeta.features.climb.ClimbUiAction.ViewTicksClick
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.features.common.ImageCarousel
import io.openbeta.features.common.MarkdownView
import io.openbeta.features.common.MetadataCard
import io.openbeta.features.common.StarRating
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.automirrored.filled.ListAlt
import io.openbeta.features.common.icons.automirrored.filled.PlaylistAddCheck
import io.openbeta.features.common.icons.filled.Bookmark
import io.openbeta.features.common.icons.filled.BookmarkBorder
import io.openbeta.features.common.icons.filled.Edit
import io.openbeta.features.common.icons.filled.Share
import io.openbeta.features.common.icons.filled.Star
import io.openbeta.features.common.icons.rounded.Warning
import io.openbeta.features.common.icons.rounded.WifiOff
import io.openbeta.features.common.lengthText
import io.openbeta.ui.common.compose.bold
import io.openbeta.ui.common.compose.clickable
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthYearFormat
import kotlinx.coroutines.flow.MutableStateFlow
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_screen_description_header
import openbeta.features.generated.resources.climb_screen_description_placeholder_signed_in
import openbeta.features.generated.resources.climb_screen_description_placeholder_signed_out
import openbeta.features.generated.resources.climb_screen_edit_button_content_description
import openbeta.features.generated.resources.climb_screen_images_placeholder_signed_in
import openbeta.features.generated.resources.climb_screen_images_placeholder_signed_out
import openbeta.features.generated.resources.climb_screen_location_header
import openbeta.features.generated.resources.climb_screen_location_placeholder_signed_in
import openbeta.features.generated.resources.climb_screen_location_placeholder_signed_out
import openbeta.features.generated.resources.climb_screen_protection_header
import openbeta.features.generated.resources.climb_screen_protection_placeholder_signed_in
import openbeta.features.generated.resources.climb_screen_protection_placeholder_signed_out
import openbeta.features.generated.resources.climb_screen_rate_button_label
import openbeta.features.generated.resources.climb_screen_show_all_images_button_label
import openbeta.features.generated.resources.climb_types
import openbeta.features.generated.resources.common_bookmark_button_label
import openbeta.features.generated.resources.common_bookmarked_button_label
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.common_share_button_label
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

private const val MIN_GALLERY_IMAGE = 6

@Composable
internal fun ClimbScreen(uiState: ClimbUiState) = ClimbScreenScaffold(
  scrollable = uiState.content is ClimbContent.Loaded,
  path = uiState.path,
  name = uiState.name,
  canEditDetails = uiState.canEditDetails,
  onBackClick = { uiState.onAction(BackClick) },
  onEditClick = { uiState.onAction(EditClick) },
  onPathSectionClick = { uiState.onAction(PathSectionClick(it)) },
) {
  val images = uiState.images.collectAsLazyPagingItems()

  when (val content = uiState.content) {
    is ClimbContent.Loaded -> {
      Content(
        content = content,
        images = images,
        uiState = uiState,
      )

      if (uiState.ratingDialog != null) {
        RatingDialog(
          state = uiState.ratingDialog,
          userRating = uiState.userRating,
          onAction = uiState.onAction,
        )
      }
    }

    ClimbContent.Loading -> Loading()
    ClimbContent.NetworkError -> NetworkError(uiState = uiState)
    ClimbContent.UnknownError -> UnknownError(uiState = uiState)
  }
}

@Composable
private fun ClimbScreenScaffold(
  scrollable: Boolean,
  path: List<String>,
  name: String,
  canEditDetails: Boolean,
  onBackClick: () -> Unit,
  onEditClick: () -> Unit,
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
    topBar = {
      TopAppBar(
        scrollBehavior = scrollBehavior,
        canEditDetails = canEditDetails,
        onBackClick = onBackClick,
        onEditClick = onEditClick,
      )
    },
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
private fun Loading(modifier: Modifier = Modifier) = Box(
  modifier = modifier
    .fillMaxSize(),
  contentAlignment = Alignment.Center,
) {
  CircularProgressIndicator()
}

@Composable
private fun Content(
  content: ClimbContent.Loaded,
  images: LazyPagingItems<Image>,
  uiState: ClimbUiState,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier.fillMaxWidth()
    .wrapContentHeight()
    .navigationBarsPadding(),
) {
  val climb = content.climb
  val typeNames = stringArrayResource(Res.array.climb_types)
  val types = climb.types.joinToString(", ") { typeNames[it.ordinal] }
  val length = climb.length?.takeIf { it > 0 }?.let { meters ->
    lengthText(
      meters = meters,
      unit = uiState.lengthUnit,
    )
  }
  val subtitle = listOfNotNull(
    climb.gradeText,
    types.takeIf { it.isNotEmpty() },
    length,
  ).joinToString(" • ")

  if (subtitle.isNotEmpty()) {
    Text(
      modifier = Modifier.padding(
        start = 16.dp,
      ),
      text = subtitle,
      style = MaterialTheme.typography.titleLarge,
    )
  }

  val stars = uiState.userRating?.toDouble() ?: climb.rating?.average
  if (stars != null) {
    StarRating(
      modifier = Modifier.padding(
        top = 8.dp,
        start = 16.dp,
      ),
      stars = stars,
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
    canAddImage = uiState.canAddImage,
    onImageClick = { uiState.onAction(ImageClick(it)) },
    emptyText = if (uiState.canAddImage) {
      stringResource(Res.string.climb_screen_images_placeholder_signed_in)
    } else {
      stringResource(Res.string.climb_screen_images_placeholder_signed_out)
    },
    onAddImageClick = { uiState.onAction(AddImageClick) },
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
    MetadataCard(
      modifier = Modifier
        .fillMaxWidth(.75f)
        .wrapContentHeight()
        .padding(top = 16.dp),
      boltCount = climb.boltCount?.takeIf { it >= 0 },
      location = climb.location,
      firstAscent = climb.fa,
      createdAt = climb.metadata.createdAt?.monthYearFormat(),
      updatedAt = climb.metadata.updatedAt?.monthYearFormat(),
      onLocationClick = { uiState.onAction(LocationClick) },
    )

    if (images.itemCount < MIN_GALLERY_IMAGE) return@Row

    TextButton(
      onClick = { uiState.onAction(ShowAllImagesClick) },
    ) {
      Text(
        text = stringResource(Res.string.climb_screen_show_all_images_button_label),
      )
    }
  }

  ButtonRow(
    modifier = Modifier.wrapContentSize()
      .padding(top = 8.dp),
    isBookmarked = content.isBookmarked,
    uiState = uiState,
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
    pitches = climb.pitches,
    uiState = uiState,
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
    uiState = uiState,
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
    uiState = uiState,
  )
}

@Composable
private fun EditButton(onClick: () -> Unit) = IconButton(
  onClick = onClick,
) {
  Icon(
    imageVector = Icons.Default.Edit,
    contentDescription = stringResource(Res.string.climb_screen_edit_button_content_description),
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
  canEditDetails: Boolean,
  onBackClick: () -> Unit,
  onEditClick: () -> Unit,
) = TopAppBar(
  title = { },
  navigationIcon = {
    NavigationButton(
      onClick = { onBackClick() },
    )
  },
  actions = { if (canEditDetails) EditButton(onClick = onEditClick) },
  scrollBehavior = scrollBehavior,
)

@Composable
private fun Path(
  path: List<String>,
  onPathSectionClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  // Deeplinks and the logbook don't have a path.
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
  uiState: ClimbUiState,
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
        onClick = { uiState.onAction(ViewTicksClick) },
      )
    }
    if (uiState.isUserLoggedIn) {
      item {
        TickButton(
          onClick = { uiState.onAction(TickClick) },
        )
      }
    }
    if (uiState.canRate) {
      item {
        RateButton(
          onClick = { uiState.onAction(RateClick) },
        )
      }
    }
    item {
      BookmarkButton(
        isBookmarked = isBookmarked,
        onClick = { uiState.onAction(BookmarkClick) },
      )
    }
    item {
      ShareButton(
        onClick = { uiState.onAction(ShareClick) },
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
private fun RateButton(onClick: () -> Unit) = AssistChip(
  onClick = { onClick() },
  leadingIcon = {
    Icon(
      imageVector = Icons.Filled.Star,
      contentDescription = null,
    )
  },
  label = { Text(stringResource(Res.string.climb_screen_rate_button_label)) },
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
  pitches: List<Pitch>,
  uiState: ClimbUiState,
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

    if (uiState.canEdit) {
      IconButton(
        onClick = { uiState.onAction(EditDescriptionClick) },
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
  } else if (pitches.isEmpty()) {
    DescriptionPlaceholder(canEdit = uiState.canEdit)
  }

  pitches.forEach { pitch ->
    PitchDescription(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 16.dp),
      pitch = pitch,
      lengthUnit = uiState.lengthUnit,
    )
  }
}

@Composable
private fun PitchDescription(
  pitch: Pitch,
  lengthUnit: LengthUnit,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
  verticalArrangement = spacedBy(4.dp),
) {
  PitchHeader(
    pitchNumber = pitch.pitchNumber,
    grade = pitch.grade,
    length = pitch.length,
    lengthUnit = lengthUnit,
    boltCount = pitch.boltCount,
  )

  if (pitch.description.isNotBlank()) {
    MarkdownView(pitch.description)
  }
}

@Composable
private fun Location(
  text: String,
  uiState: ClimbUiState,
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

    if (uiState.canEdit) {
      IconButton(
        onClick = { uiState.onAction(EditLocationClick) },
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
    LocationPlaceholder(canEdit = uiState.canEdit)
  }
}

@Composable
private fun Protection(
  text: String,
  uiState: ClimbUiState,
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

    if (uiState.canEdit) {
      IconButton(
        onClick = { uiState.onAction(EditProtectionClick) },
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
    ProtectionPlaceholder(canEdit = uiState.canEdit)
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
  uiState: ClimbUiState,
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
  uiState: ClimbUiState,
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
private fun LoadingPreview(
  @PreviewParameter(ClimbPreviewParameterProvider::class) climb: Climb,
) = OpenBetaTheme {
  val images = MutableStateFlow(PagingData.empty<Image>())

  Surface {
    ClimbScreen(
      uiState = ClimbUiState(
        name = climb.name,
        path = climb.pathTokens,
        content = ClimbContent.Loading,
        images = images,
        lengthUnit = LengthUnit.Metric,
        isUserLoggedIn = true,
        canEdit = true,
        canEditDetails = true,
        canAddImage = true,
        canRate = false,
        userRating = null,
        onAction = {},
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun MultiPitchDescriptionPreview() = OpenBetaTheme {
  Surface {
    Description(
      modifier = Modifier.padding(16.dp),
      text = "A classic line up the center of the tower, with a short crux and a spacious belay at each ledge.",
      pitches = listOf(
        Pitch(
          id = "1",
          pitchNumber = 1,
          description = "Climb the left-facing corner to a large ledge.",
          length = 30,
          boltCount = 4,
          grade = "5.9",
          types = listOf(Type.TRAD),
        ),
        Pitch(
          id = "2",
          pitchNumber = 2,
          description = "Pull the **small roof**, then follow thin face holes up and right.",
          length = 25,
          boltCount = 1,
          grade = "5.10a",
          types = listOf(Type.SPORT),
        ),
        Pitch(
          id = "3",
          pitchNumber = 3,
          description = "",
          length = null,
          boltCount = null,
          grade = "5.7",
          types = emptyList(),
        ),
      ),
      uiState = ClimbUiState(
        name = "",
        path = emptyList(),
        content = ClimbContent.Loading,
        images = MutableStateFlow(PagingData.empty()),
        lengthUnit = LengthUnit.Imperial,
        isUserLoggedIn = true,
        canEdit = true,
        canEditDetails = true,
        canAddImage = false,
        canRate = true,
        userRating = 3,
        onAction = {},
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun ClimbScreenPreview(
  @PreviewParameter(ClimbPreviewParameterProvider::class) climb: Climb,
) = OpenBetaTheme {
  val images = MutableStateFlow(PagingData.empty<Image>())

  Surface {
    ClimbScreen(
      uiState = ClimbUiState(
        name = climb.name,
        path = climb.pathTokens,
        content = ClimbContent.Loaded(
          climb = climb,
          isBookmarked = false,
        ),
        images = images,
        lengthUnit = LengthUnit.Metric,
        isUserLoggedIn = true,
        canEdit = true,
        canEditDetails = true,
        canAddImage = false,
        canRate = true,
        userRating = 3,
        onAction = {},
      ),
    )
  }
}
