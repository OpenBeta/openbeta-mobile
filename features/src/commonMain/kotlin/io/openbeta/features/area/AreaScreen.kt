package io.openbeta.features.area

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import io.openbeta.data.area.Area
import io.openbeta.data.climb.Type
import io.openbeta.data.media.Image
import io.openbeta.features.area.AreaUiAction.AddImageClick
import io.openbeta.features.area.AreaUiAction.AreaClick
import io.openbeta.features.area.AreaUiAction.BackClick
import io.openbeta.features.area.AreaUiAction.BookmarkClick
import io.openbeta.features.area.AreaUiAction.ClimbClick
import io.openbeta.features.area.AreaUiAction.DownloadClick
import io.openbeta.features.area.AreaUiAction.DownloadDialogConfirmClick
import io.openbeta.features.area.AreaUiAction.DownloadDialogDismissClick
import io.openbeta.features.area.AreaUiAction.DownloadImagesCheckedChange
import io.openbeta.features.area.AreaUiAction.EditDescriptionClick
import io.openbeta.features.area.AreaUiAction.EditLocationClick
import io.openbeta.features.area.AreaUiAction.FilterClimbsClick
import io.openbeta.features.area.AreaUiAction.HomeClick
import io.openbeta.features.area.AreaUiAction.ImageClick
import io.openbeta.features.area.AreaUiAction.ImageTagClick
import io.openbeta.features.area.AreaUiAction.LocationClick
import io.openbeta.features.area.AreaUiAction.OrganizationClick
import io.openbeta.features.area.AreaUiAction.PathSectionClick
import io.openbeta.features.area.AreaUiAction.RetryClick
import io.openbeta.features.area.AreaUiAction.ShareClick
import io.openbeta.features.area.AreaUiAction.ShowAllImagesClick
import io.openbeta.features.area.AreaUiAction.ViewOnMapClick
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.features.common.ImageCarousel
import io.openbeta.features.common.MarkdownView
import io.openbeta.features.common.MetadataCard
import io.openbeta.features.common.StarRating
import io.openbeta.features.common.VScaleGradeGraph
import io.openbeta.features.common.YdsGradeGraph
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.filled.Bookmark
import io.openbeta.features.common.icons.filled.BookmarkBorder
import io.openbeta.features.common.icons.filled.Download
import io.openbeta.features.common.icons.filled.DownloadDone
import io.openbeta.features.common.icons.filled.Edit
import io.openbeta.features.common.icons.filled.Home
import io.openbeta.features.common.icons.filled.Share
import io.openbeta.features.common.icons.filled.Tune
import io.openbeta.features.common.icons.outlined.Map
import io.openbeta.features.common.icons.rounded.Warning
import io.openbeta.features.common.icons.rounded.WifiOff
import io.openbeta.features.map.LocalCragMapState
import io.openbeta.ui.common.compose.bold
import io.openbeta.ui.common.compose.clickable
import io.openbeta.ui.common.compose.underline
import io.openbeta.ui.common.compose.url
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthYearFormat
import io.openbeta.util.common.numbers.toMb
import kotlinx.coroutines.flow.MutableStateFlow
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.area_screen_description_header
import openbeta.features.generated.resources.area_screen_description_placeholder_signed_in
import openbeta.features.generated.resources.area_screen_description_placeholder_signed_out
import openbeta.features.generated.resources.area_screen_download_dialog_body
import openbeta.features.generated.resources.area_screen_download_dialog_include_images
import openbeta.features.generated.resources.area_screen_download_dialog_title
import openbeta.features.generated.resources.area_screen_download_too_large_dialog_body
import openbeta.features.generated.resources.area_screen_download_too_large_dialog_title
import openbeta.features.generated.resources.area_screen_empty_area_header
import openbeta.features.generated.resources.area_screen_empty_area_placeholder
import openbeta.features.generated.resources.area_screen_images_placeholder_signed_in
import openbeta.features.generated.resources.area_screen_images_placeholder_signed_out
import openbeta.features.generated.resources.area_screen_location_header
import openbeta.features.generated.resources.area_screen_location_placeholder_signed_in
import openbeta.features.generated.resources.area_screen_location_placeholder_signed_out
import openbeta.features.generated.resources.area_screen_number_of_areas
import openbeta.features.generated.resources.area_screen_number_of_climbs
import openbeta.features.generated.resources.area_screen_number_of_pitches
import openbeta.features.generated.resources.area_screen_organizations_header
import openbeta.features.generated.resources.area_screen_show_all_images_button_label
import openbeta.features.generated.resources.area_screen_v_scale_header
import openbeta.features.generated.resources.area_screen_view_on_map_button_label
import openbeta.features.generated.resources.area_screen_yds_header
import openbeta.features.generated.resources.climb_types
import openbeta.features.generated.resources.common_bookmark_button_label
import openbeta.features.generated.resources.common_bookmarked_button_label
import openbeta.features.generated.resources.common_cancel_button_label
import openbeta.features.generated.resources.common_download_button_label
import openbeta.features.generated.resources.common_downloaded_button_label
import openbeta.features.generated.resources.common_downloading_button_label
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.common_ok_button_label
import openbeta.features.generated.resources.common_share_button_label
import openbeta.features.generated.resources.common_urls_open_beta
import openbeta.features.generated.resources.common_urls_open_beta_no_scheme
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

private const val MIN_GALLERY_IMAGE = 6

@Composable
internal fun AreaScreen(uiState: AreaUiState) = AreaScreenScaffold(
  scrollable = uiState.content is AreaContent.Loaded,
  path = uiState.path,
  name = uiState.name,
  onBackClick = { uiState.onAction(BackClick) },
  onHomeClick = { uiState.onAction(HomeClick) },
  onPathSectionClick = { uiState.onAction(PathSectionClick(it)) },
) {
  val images = uiState.images.collectAsLazyPagingItems()

  when (val content = uiState.content) {
    is AreaContent.Loaded -> {
      Content(
        content = content,
        images = images,
        uiState = uiState,
      )

      if (content.showDownloadDialog) {
        if (content.isTooLargeToDownload) {
          AreaTooLargeDialog(uiState = uiState)
        } else {
          DownloadConfirmationDialog(
            includeImages = content.downloadImagesChecked,
            imageByteEstimate = content.area.imageByteSum,
            uiState = uiState,
          )
        }
      }
    }

    AreaContent.Loading -> Loading(modifier = Modifier.fillMaxSize())
    AreaContent.NetworkError -> NetworkError(uiState = uiState)
    AreaContent.UnknownError -> UnknownError(uiState = uiState)
  }
}

@Composable
private fun AreaScreenScaffold(
  scrollable: Boolean,
  path: List<String>,
  name: String,
  onBackClick: () -> Unit,
  onHomeClick: () -> Unit,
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
        onBackClick = onBackClick,
        onHomeClick = onHomeClick,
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
  content: AreaContent.Loaded,
  images: LazyPagingItems<Image>,
  uiState: AreaUiState,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier
    .padding(top = 16.dp)
    .fillMaxWidth()
    .navigationBarsPadding(),
) {
  val area = content.area
  ImageCarousel(
    modifier = Modifier
      .padding(
        start = 16.dp,
        end = 16.dp,
      )
      .fillMaxWidth()
      .height(250.dp),
    images = images,
    shouldDisplayTags = true,
    canAddImage = uiState.canAddImage,
    onImageClick = { uiState.onAction(ImageClick(it)) },
    emptyText = if (uiState.canAddImage) {
      stringResource(Res.string.area_screen_images_placeholder_signed_in)
    } else {
      stringResource(Res.string.area_screen_images_placeholder_signed_out)
    },
    onTagClick = { uiState.onAction(ImageTagClick(it)) },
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
      location = area.location,
      createdAt = area.metadata.createdAt.monthYearFormat(),
      updatedAt = area.metadata.updatedAt.monthYearFormat(),
      onLocationClick = { uiState.onAction(LocationClick) },
      firstAscent = null,
    )

    if (images.itemCount < MIN_GALLERY_IMAGE) return@Row

    TextButton(
      onClick = { uiState.onAction(ShowAllImagesClick) },
    ) {
      Text(
        text = stringResource(Res.string.area_screen_show_all_images_button_label),
      )
    }
  }

  ButtonRow(
    modifier = Modifier.wrapContentSize(),
    isBookmarked = content.isBookmarked,
    isDownloaded = content.isDownloaded,
    downloadInProgress = content.downloadInProgress,
    uiState = uiState,
  )

  if (area.climbCount.roped >= 10) {
    Text(
      modifier = Modifier
        .padding(
          top = 8.dp,
          start = 16.dp,
        ),
      text = stringResource(
        resource = Res.string.area_screen_yds_header,
        formatArgs = arrayOf(area.climbCount.roped),
      ),
      style = MaterialTheme.typography.titleMedium,
    )

    YdsGradeGraph(
      modifier = Modifier
        .fillMaxWidth()
        .height(100.dp)
        .padding(top = 4.dp),
      gradeToCountMap = area.gradeMap,
    )
  }

  if (area.climbCount.bouldering >= 10) {
    Text(
      modifier = Modifier
        .padding(
          top = 8.dp,
          start = 16.dp,
        ),
      text = stringResource(
        resource = Res.string.area_screen_v_scale_header,
        formatArgs = arrayOf(area.climbCount.bouldering),
      ),
      style = MaterialTheme.typography.titleMedium,
    )

    VScaleGradeGraph(
      modifier = Modifier
        .fillMaxWidth()
        .height(100.dp)
        .padding(top = 4.dp),
      gradeToCountMap = area.gradeMap,
    )
  }

  Description(
    modifier = Modifier
      .fillMaxWidth()
      .padding(
        top = 8.dp,
        start = 16.dp,
        end = 16.dp,
      ),
    text = area.description,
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
    text = area.areaLocation,
    uiState = uiState,
  )

  if (area.organizations.isNotEmpty()) {
    Organizations(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 8.dp),
      organizations = area.organizations,
      uiState = uiState,
    )
  }

  ListContent(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 16.dp),
    area = area,
    filteredClimbIds = content.filteredClimbIds,
    uiState = uiState,
  )
}

@Composable
private fun TopAppBar(
  scrollBehavior: TopAppBarScrollBehavior,
  onBackClick: () -> Unit,
  onHomeClick: () -> Unit,
) = TopAppBar(
  title = { },
  navigationIcon = {
    NavigationButton(
      onClick = { onBackClick() },
    )
  },
  actions = {
    IconButton(
      onClick = { onHomeClick() },
    ) {
      Icon(
        imageVector = Icons.Filled.Home,
        contentDescription = null,
      )
    }
  },
  scrollBehavior = scrollBehavior,
)

@Composable
private fun NavigationButton(onClick: () -> Unit) = IconButton(
  onClick = { onClick() },
) {
  Icon(
    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
    contentDescription = null,
  )
}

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
      ) { append(pathSection) }
      append(" / ")
    }
    bold { append(path.last()) }
  }
  Text(
    modifier = modifier,
    text = pathString,
    style = MaterialTheme.typography.bodyLarge,
  )
}

@Composable
private fun Description(
  text: String,
  uiState: AreaUiState,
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
  } else {
    DescriptionPlaceholder(canEdit = uiState.canEdit)
  }
}

@Composable
private fun DescriptionHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.area_screen_description_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun DescriptionPlaceholder(canEdit: Boolean) = Text(
  text = if (canEdit) {
    stringResource(Res.string.area_screen_description_placeholder_signed_in)
  } else {
    stringResource(Res.string.area_screen_description_placeholder_signed_out)
  },
  style = MaterialTheme.typography.bodyMedium,
)

@Composable
private fun Location(
  text: String,
  uiState: AreaUiState,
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
private fun LocationHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.area_screen_location_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun LocationPlaceholder(canEdit: Boolean) = Text(
  text = if (canEdit) {
    stringResource(Res.string.area_screen_location_placeholder_signed_in)
  } else {
    stringResource(Res.string.area_screen_location_placeholder_signed_out)
  },
  style = MaterialTheme.typography.bodyMedium,
)

@Composable
private fun Organizations(
  organizations: List<Area.Organization>,
  uiState: AreaUiState,
  modifier: Modifier = Modifier,
) = Column(modifier = modifier) {
  OrganizationsHeader(
    modifier = Modifier.padding(
      horizontal = 16.dp,
    ),
  )

  LazyRow(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 8.dp),
    contentPadding = PaddingValues(
      horizontal = 16.dp,
    ),
    horizontalArrangement = spacedBy(16.dp),
  ) {
    items(
      items = organizations,
      key = { it.id },
    ) { organization ->
      OrganizationCard(
        organization = organization,
        uiState = uiState,
      )
    }
  }
}

@Composable
private fun ButtonRow(
  isBookmarked: Boolean,
  isDownloaded: Boolean,
  downloadInProgress: Boolean,
  uiState: AreaUiState,
  modifier: Modifier = Modifier,
) {
  val cragMapState = LocalCragMapState.current
  LazyRow(
    modifier = modifier.padding(
      top = 8.dp,
    ),
    contentPadding = PaddingValues(
      horizontal = 16.dp,
    ),
    horizontalArrangement = spacedBy(8.dp),
  ) {
    item {
      ViewOnMapButton(
        onClick = {
          cragMapState.clearSelection()
          uiState.onAction(ViewOnMapClick)
        },
      )
    }
    item {
      DownloadButton(
        downloaded = isDownloaded,
        downloadInProgress = downloadInProgress,
        onClick = { uiState.onAction(DownloadClick) },
      )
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
private fun ViewOnMapButton(onClick: () -> Unit) = AssistChip(
  onClick = { onClick() },
  leadingIcon = {
    Icon(
      imageVector = Icons.Outlined.Map,
      contentDescription = null,
    )
  },
  label = { Text(stringResource(Res.string.area_screen_view_on_map_button_label)) },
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
private fun DownloadConfirmationDialog(
  includeImages: Boolean,
  imageByteEstimate: Long,
  uiState: AreaUiState,
) = AlertDialog(
  onDismissRequest = { uiState.onAction(DownloadDialogDismissClick) },
  title = { Text(text = stringResource(Res.string.area_screen_download_dialog_title)) },
  text = {
    Column(verticalArrangement = spacedBy(8.dp)) {
      Text(text = stringResource(Res.string.area_screen_download_dialog_body))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Checkbox(
          checked = includeImages,
          onCheckedChange = { uiState.onAction(DownloadImagesCheckedChange(it)) },
        )
        Text(
          text = stringResource(
            resource = Res.string.area_screen_download_dialog_include_images,
            formatArgs = arrayOf(imageByteEstimate.toMb()),
          ),
        )
      }
    }
  },
  confirmButton = {
    TextButton(onClick = { uiState.onAction(DownloadDialogConfirmClick) }) {
      Text(text = stringResource(Res.string.common_download_button_label))
    }
  },
  dismissButton = {
    TextButton(onClick = { uiState.onAction(DownloadDialogDismissClick) }) {
      Text(text = stringResource(Res.string.common_cancel_button_label))
    }
  },
)

@Composable
private fun AreaTooLargeDialog(uiState: AreaUiState) = AlertDialog(
  onDismissRequest = { uiState.onAction(DownloadDialogDismissClick) },
  title = { Text(text = stringResource(Res.string.area_screen_download_too_large_dialog_title)) },
  text = { Text(text = stringResource(Res.string.area_screen_download_too_large_dialog_body)) },
  confirmButton = {
    TextButton(onClick = { uiState.onAction(DownloadDialogDismissClick) }) {
      Text(text = stringResource(Res.string.common_ok_button_label))
    }
  },
)

@Composable
private fun DownloadButton(
  downloaded: Boolean,
  downloadInProgress: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) = AssistChip(
  modifier = modifier.animateContentSize(),
  onClick = { onClick() },
  leadingIcon = {
    AnimatedVisibility(
      visible = downloadInProgress,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      CircularProgressIndicator(
        modifier = Modifier.size(AssistChipDefaults.IconSize),
        strokeWidth = 2.dp,
      )
    }
    AnimatedVisibility(
      visible = !downloadInProgress && downloaded,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Icon(
        imageVector = Icons.Filled.DownloadDone,
        contentDescription = null,
      )
    }
    AnimatedVisibility(
      visible = !downloadInProgress && !downloaded,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Icon(
        imageVector = Icons.Filled.Download,
        contentDescription = null,
      )
    }
  },
  label = {
    val label = when {
      downloadInProgress -> Res.string.common_downloading_button_label
      downloaded -> Res.string.common_downloaded_button_label
      else -> Res.string.common_download_button_label
    }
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
private fun OrganizationsHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.area_screen_organizations_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun OrganizationCard(
  organization: Area.Organization,
  uiState: AreaUiState,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    modifier = modifier.widthIn(
      max = 200.dp,
    ),
    onClick = { uiState.onAction(OrganizationClick(organization)) },
  ) {
    ListItem(
      colors = ListItemDefaults.colors(
        containerColor = Color.Transparent,
      ),
      supportingContent = {
        organization.website?.let { website ->
          Text(
            text = website,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      },
    ) {
      Text(
        text = organization.name,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ListContent(
  area: Area,
  filteredClimbIds: List<String>,
  uiState: AreaUiState,
  modifier: Modifier = Modifier,
) = if (area.children.isEmpty() && area.climbs.isNotEmpty()) {
  ClimbList(
    modifier = modifier,
    area = area,
    filteredClimbIds = filteredClimbIds,
    uiState = uiState,
  )
} else if (area.climbs.isEmpty() && area.children.isNotEmpty()) {
  AreaList(
    modifier = modifier,
    area = area,
    uiState = uiState,
  )
} else {
  EmptyAreaPlaceholder(
    modifier = modifier,
  )
}

@Composable
private fun AreaList(
  area: Area,
  uiState: AreaUiState,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
) {
  Text(
    modifier = Modifier.padding(
      vertical = 8.dp,
      horizontal = 16.dp,
    ),
    text = pluralStringResource(
      resource = Res.plurals.area_screen_number_of_areas,
      quantity = area.children.size,
      formatArgs = arrayOf(area.children.size),
    ),
    style = MaterialTheme.typography.titleLarge,
  )
  HorizontalDivider()
  area.children.forEachIndexed { index, child ->
    AreaListItem(
      areaChild = child,
      uiState = uiState,
    )
    if (index < area.children.size - 1) {
      HorizontalDivider(
        modifier = Modifier.padding(
          horizontal = 16.dp,
        ),
      )
    }
  }
}

@Composable
private fun AreaListItem(
  areaChild: Area.Child,
  uiState: AreaUiState,
) {
  ListItem(
    modifier = Modifier.clickable { uiState.onAction(AreaClick(areaChild.id)) },
    supportingContent = { AreaListItemSubtitle(areaChild) },
  ) {
    Text(areaChild.name)
  }
}

@Composable
private fun AreaListItemSubtitle(area: Area.Child) {
  val climbsText = pluralStringResource(
    resource = Res.plurals.area_screen_number_of_climbs,
    quantity = area.totalClimbs,
    formatArgs = arrayOf(area.totalClimbs),
  )
  val areasText = pluralStringResource(
    resource = Res.plurals.area_screen_number_of_areas,
    quantity = area.numberOfChildren,
    formatArgs = arrayOf(area.numberOfChildren),
  )
  val subtitle = StringBuilder().apply {
    append(climbsText)
    if (area.numberOfChildren > 0) {
      append(" • ")
      append(areasText)
    }
  }.toString()

  Text(subtitle)
}

@Composable
private fun ClimbList(
  area: Area,
  filteredClimbIds: List<String>,
  uiState: AreaUiState,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
) {
  ClimbListHeader(
    area = area,
    uiState = uiState,
  )
  HorizontalDivider()
  area.climbs.forEachIndexed { index, climb ->
    val isFilteredOut = !filteredClimbIds.contains(climb.id)
    ClimbListItem(
      climb = climb,
      isFilteredOut = isFilteredOut,
      uiState = uiState,
    )
    if (index < area.climbs.size - 1) {
      HorizontalDivider(
        modifier = Modifier.padding(
          horizontal = 16.dp,
        ),
      )
    }
  }
}

@Composable
private fun ClimbListHeader(
  area: Area,
  uiState: AreaUiState,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier.fillMaxWidth(),
  horizontalArrangement = Arrangement.SpaceBetween,
) {
  Text(
    modifier = Modifier.padding(
      vertical = 8.dp,
      horizontal = 16.dp,
    ),
    text = pluralStringResource(
      resource = Res.plurals.area_screen_number_of_climbs,
      quantity = area.climbs.size,
      formatArgs = arrayOf(area.climbs.size),
    ),
    style = MaterialTheme.typography.titleLarge,
  )
  IconButton(
    onClick = { uiState.onAction(FilterClimbsClick) },
  ) {
    Icon(
      imageVector = Icons.Filled.Tune,
      contentDescription = null,
    )
  }
}

@Composable
private fun ClimbListItem(
  climb: Area.Climb,
  isFilteredOut: Boolean,
  uiState: AreaUiState,
) {
  val textColor = if (isFilteredOut) {
    MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
  } else {
    MaterialTheme.colorScheme.onBackground
  }
  ListItem(
    modifier = Modifier.clickable { uiState.onAction(ClimbClick(climb.id)) },
    supportingContent = {
      ClimbListItemSubtitle(
        climb = climb,
        textColor = textColor,
      )
    },
    trailingContent = {
      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = spacedBy(4.dp),
      ) {
        climb.gradeText?.let { gradeText ->
          Text(
            text = gradeText,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
          )
        }
        climb.rating?.let { rating ->
          StarRating(
            modifier = Modifier.alpha(if (isFilteredOut) 0.5f else 1f),
            stars = rating.average,
            starSize = 16.dp,
          )
        }
      }
    },
  ) {
    Text(
      text = climb.name,
      color = textColor,
    )
  }
}

@Composable
private fun ClimbListItemSubtitle(
  climb: Area.Climb,
  textColor: Color,
) {
  val typeNames = stringArrayResource(Res.array.climb_types)
  val types = climb.types.joinToString(", ") { typeNames[it.ordinal] }
  val pitches = pluralStringResource(
    resource = Res.plurals.area_screen_number_of_pitches,
    quantity = climb.numberOfPitches,
    formatArgs = arrayOf(climb.numberOfPitches),
  )
  val isBoulder = climb.types.contains(Type.BOULDERING)
  val subtitle = if (isBoulder) types else "$types • $pitches"

  Text(
    text = subtitle,
    color = textColor,
  )
}

@Composable
private fun EmptyAreaPlaceholder(modifier: Modifier = Modifier) = Column(
  modifier = modifier,
) {
  Text(
    modifier = Modifier.padding(
      horizontal = 16.dp,
    ),
    text = stringResource(Res.string.area_screen_empty_area_header),
    style = MaterialTheme.typography.titleLarge,
  )
  val descriptionString = buildAnnotatedString {
    append(stringResource(Res.string.area_screen_empty_area_placeholder))

    append(" ")

    val openBetaUrl = stringResource(Res.string.common_urls_open_beta)
    val openBetaUrlNoScheme = stringResource(Res.string.common_urls_open_beta_no_scheme)
    underline {
      url(openBetaUrl) {
        append(openBetaUrlNoScheme)
      }
      append("!")
    }
  }
  Text(
    modifier = Modifier.padding(
      horizontal = 16.dp,
    ),
    text = descriptionString,
    style = MaterialTheme.typography.bodyLarge,
  )
}

@Composable
private fun NetworkError(
  uiState: AreaUiState,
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
  uiState: AreaUiState,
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
private fun LoadingPreview() = OpenBetaTheme {
  val images = MutableStateFlow(PagingData.empty<Image>())

  Surface {
    AreaScreen(
      uiState = AreaUiState(
        name = "Lower Devil's Canyon",
        path = listOf(
          "USA",
          "Arizona",
          "Central Arizona",
          "Queen Creek Canyon",
          "Lower Devil's Canyon",
        ),
        content = AreaContent.Loading,
        images = images,
        canEdit = false,
        canAddImage = false,
        onAction = {},
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun AreaScreenPreview(
  @PreviewParameter(AreaPreviewParameterProvider::class) area: Area,
) = OpenBetaTheme {
  val images = MutableStateFlow(PagingData.empty<Image>())

  Surface {
    AreaScreen(
      uiState = AreaUiState(
        name = area.name,
        path = area.path,
        content = AreaContent.Loaded(
          area = area,
          isBookmarked = false,
        ),
        images = images,
        canEdit = false,
        canAddImage = false,
        onAction = {},
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun ClimbListPreview() = OpenBetaTheme {
  val area = AreaPreviewParameterProvider().values.first { it.climbs.isNotEmpty() }

  Surface {
    ClimbList(
      area = area,
      filteredClimbIds = listOf("1", "2"),
      uiState = AreaUiState(
        name = area.name,
        path = area.path,
        content = AreaContent.Loading,
        images = MutableStateFlow(PagingData.empty()),
        canEdit = false,
        canAddImage = false,
        onAction = {},
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun NetworkErrorPreview() = OpenBetaTheme {
  val images = MutableStateFlow(PagingData.empty<Image>())

  Surface {
    AreaScreen(
      uiState = AreaUiState(
        name = "Lower Devil's Canyon",
        path = listOf(
          "USA",
          "Arizona",
          "Central Arizona",
          "Queen Creek Canyon",
          "Lower Devil's Canyon",
        ),
        content = AreaContent.NetworkError,
        images = images,
        canEdit = false,
        canAddImage = false,
        onAction = {},
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun UnknownErrorPreview() = OpenBetaTheme {
  val images = MutableStateFlow(PagingData.empty<Image>())

  Surface {
    AreaScreen(
      uiState = AreaUiState(
        name = "Lower Devil's Canyon",
        path = listOf(
          "USA",
          "Arizona",
          "Central Arizona",
          "Queen Creek Canyon",
          "Lower Devil's Canyon",
        ),
        content = AreaContent.UnknownError,
        images = images,
        canEdit = false,
        canAddImage = false,
        onAction = {},
      ),
    )
  }
}
