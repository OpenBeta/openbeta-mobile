package io.openbeta.features.imageviewer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.LocalPlatformContext
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Size.Companion.ORIGINAL
import io.openbeta.data.media.Image
import io.openbeta.features.common.ImagePlaceholder
import io.openbeta.features.common.ImageTag
import io.openbeta.features.common.MoreImageTags
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.filled.BrokenImage
import io.openbeta.features.common.icons.outlined.Person
import io.openbeta.features.common.icons.outlined.Sell
import io.openbeta.features.common.sortedForDisplay
import io.openbeta.features.imageviewer.ImageViewerUiAction.BackClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.MoreTagsClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.ScreenClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.TagClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.TagsSheetDismiss
import io.openbeta.features.imageviewer.ImageViewerUiAction.UsernameClick
import io.openbeta.util.common.log.ImageRequestLogger
import me.saket.telephoto.zoomable.EnabledZoomGestures
import me.saket.telephoto.zoomable.ZoomableContentLocation.Companion.scaledInsideAndCenterAligned
import me.saket.telephoto.zoomable.ZoomableState
import me.saket.telephoto.zoomable.rememberZoomableState
import me.saket.telephoto.zoomable.zoomable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.image_viewer_tags_sheet_areas_header
import openbeta.features.generated.resources.image_viewer_tags_sheet_climbs_header
import org.jetbrains.compose.resources.stringResource

private const val MAX_VISIBLE_TAGS = 3

@Suppress("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
internal fun ImageViewerScreen(uiState: ImageViewerUiState) = Scaffold(
  modifier = Modifier.background(Color.Black),
  topBar = { TopAppBar(uiState = uiState) },
) {
  ImageViewerContent(uiState = uiState)
  uiState.tagsSheetTags?.let { tags ->
    TagsSheet(
      tags = tags,
      onAction = uiState.onAction,
    )
  }
}

@Composable
private fun TopAppBar(uiState: ImageViewerUiState) = TopAppBar(
  colors = TopAppBarDefaults.topAppBarColors(
    containerColor = Color.Transparent,
    navigationIconContentColor = Color.White,
  ),
  title = { },
  navigationIcon = {
    AnimatedVisibility(
      visible = uiState.uiVisible,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      BackButton(onClick = { uiState.onAction(BackClick) })
    }
  },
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
private fun Loading() = Box(
  modifier = Modifier.fillMaxSize(),
  contentAlignment = Alignment.Center,
) {
  CircularProgressIndicator()
}

@Composable
private fun ImageViewerContent(uiState: ImageViewerUiState) {
  val images = uiState.images.collectAsLazyPagingItems()
  val pagerState = rememberPagerState(
    initialPage = uiState.index,
    pageCount = { images.itemCount },
  )

  HorizontalPager(
    state = pagerState,
    modifier = Modifier
      .fillMaxSize()
      .background(color = Color.Black),
    key = { index -> images.peek(index)?.id ?: index },
  ) { page ->
    val image = images[page]

    Box(
      modifier = Modifier.fillMaxSize()
        .clickable(
          interactionSource = null,
          indication = null,
        ) { uiState.onAction(ScreenClick) },
      contentAlignment = Alignment.Center,
    ) {
      val zoomableState = rememberZoomableState()
      var zoomEnabled by remember { mutableStateOf(false) }
      image?.let {
        SubcomposeAsyncImage(
          modifier = Modifier.fillMaxSize()
            .zoomable(
              gestures = EnabledZoomGestures(zoom = zoomEnabled),
              state = zoomableState,
              onClick = { uiState.onAction(ScreenClick) },
            ),
          loading = { Loading() },
          error = { ImagePlaceholder(icon = Icons.Filled.BrokenImage) },
          model = ImageRequest.Builder(LocalPlatformContext.current)
            .data(image.url)
            .listener(ImageRequestLogger(image.url))
            .size(ORIGINAL)
            .crossfade(true)
            .build(),
          onSuccess = { zoomEnabled = true },
          contentDescription = null,
          contentScale = ContentScale.FillWidth,
        )
        AnimatedVisibility(
          modifier = Modifier.align(Alignment.BottomStart),
          visible = uiState.uiVisible,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          Tags(
            username = image.username,
            userId = image.userId,
            tags = image.tags,
            onAction = uiState.onAction,
          )
        }
      } ?: Loading()
    }
  }
}

@Composable
private fun Tags(
  userId: String,
  username: String,
  tags: List<Image.Tag>,
  onAction: (ImageViewerUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier
    .systemBarsPadding()
    .padding(vertical = 16.dp),
  verticalArrangement = Arrangement.spacedBy(4.dp),
) {
  val sortedTags = tags.sortedForDisplay()
  val visibleTags = sortedTags.take(MAX_VISIBLE_TAGS)
  ImageTag(
    modifier = Modifier.padding(horizontal = 16.dp),
    name = username,
    icon = Icons.Outlined.Person,
    onClick = { onAction(UsernameClick(userId)) },
  )
  LazyRow(
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items(
      items = visibleTags,
      key = { it.id },
    ) { tag ->
      ImageTag(
        name = tag.name,
        onClick = { onAction(TagClick(tag)) },
      )
    }
    if (sortedTags.size > visibleTags.size) {
      item {
        MoreImageTags(
          count = sortedTags.size - visibleTags.size,
          onClick = { onAction(MoreTagsClick(sortedTags)) },
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TagsSheet(
  tags: List<Image.Tag>,
  onAction: (ImageViewerUiAction) -> Unit,
) = ModalBottomSheet(
  onDismissRequest = { onAction(TagsSheetDismiss) },
) {
  val tagsByType = tags.groupBy { it.type }
  LazyColumn {
    for ((type, typeTags) in tagsByType) {
      item(key = type) {
        Text(
          modifier = Modifier.padding(
            horizontal = 16.dp,
            vertical = 8.dp,
          ),
          text = stringResource(
            when (type) {
              Image.Tag.Type.Climb -> Res.string.image_viewer_tags_sheet_climbs_header
              Image.Tag.Type.Area -> Res.string.image_viewer_tags_sheet_areas_header
            },
          ),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      items(
        items = typeTags,
        key = { it.id },
      ) { tag ->
        ListItem(
          modifier = Modifier.clickable { onAction(TagClick(tag)) },
          leadingContent = {
            Icon(
              imageVector = Icons.Outlined.Sell,
              contentDescription = null,
            )
          },
        ) {
          Text(text = tag.name)
        }
      }
    }
  }
}

private fun ZoomableState.setContentLocation(image: coil3.Image) {
  val imageSize = Size(
    width = image.width.toFloat(),
    height = image.height.toFloat(),
  )
  setContentLocation(scaledInsideAndCenterAligned(imageSize))
}
