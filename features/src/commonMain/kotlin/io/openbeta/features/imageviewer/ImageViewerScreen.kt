package io.openbeta.features.imageviewer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePainter
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.compose.LocalPlatformContext
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import coil3.compose.asPainter
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.crossfade
import coil3.size.Size.Companion.ORIGINAL
import io.openbeta.data.media.Image
import io.openbeta.features.common.ImagePlaceholder
import io.openbeta.features.common.ImageTag
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.filled.BrokenImage
import io.openbeta.features.common.icons.outlined.Person
import io.openbeta.features.imageviewer.ImageViewerUiAction.BackClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.ScreenClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.TagClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.UsernameClick
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.log.ImageRequestLogger
import kotlinx.coroutines.flow.MutableStateFlow
import me.saket.telephoto.zoomable.EnabledZoomGestures
import me.saket.telephoto.zoomable.ZoomableContentLocation.Companion.scaledInsideAndCenterAligned
import me.saket.telephoto.zoomable.ZoomableState
import me.saket.telephoto.zoomable.rememberZoomableState
import me.saket.telephoto.zoomable.zoomable

private val ScrimFadeHeight = 32.dp

@Suppress("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
internal fun ImageViewerScreen(uiState: ImageViewerUiState) = Scaffold(
  modifier = Modifier.background(Color.Black),
  topBar = { TopAppBar(uiState = uiState) },
) {
  ImageViewerContent(uiState = uiState)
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
          loading = { state -> if (state.painter != null) SubcomposeAsyncImageContent() else Loading() },
          error = { ImagePlaceholder(icon = Icons.Filled.BrokenImage) },
          model = ImageRequest.Builder(LocalPlatformContext.current)
            .data(image.url)
            .listener(ImageRequestLogger(image.url))
            .placeholderMemoryCacheKey(image.url)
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
          ImageDetails(
            image = image,
            onAction = uiState.onAction,
          )
        }
      } ?: Loading()
    }
  }
}

@Composable
private fun ImageDetails(
  image: Image,
  onAction: (ImageViewerUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier
    .fillMaxWidth()
    .then(if (image.description == null) Modifier else Modifier.scrim())
    .padding(top = ScrimFadeHeight)
    .navigationBarsPadding()
    .padding(
      start = 16.dp,
      end = 16.dp,
      bottom = 16.dp,
    ),
) {
  image.description?.let { description ->
    Description(
      modifier = Modifier.padding(bottom = 8.dp),
      description = description,
    )
  }
  Tags(
    username = image.username,
    userId = image.userId,
    tags = image.tags,
    onAction = onAction,
  )
}

private fun Modifier.scrim() = drawBehind {
  drawRect(
    Brush.verticalGradient(
      colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)),
      endY = ScrimFadeHeight.toPx(),
    ),
  )
}

@Composable
private fun Description(
  description: String,
  modifier: Modifier = Modifier,
) = Text(
  modifier = modifier
    .heightIn(max = 160.dp)
    .verticalScroll(rememberScrollState()),
  text = description,
  style = MaterialTheme.typography.bodyLarge,
  color = Color.White,
)

@Composable
private fun Tags(
  userId: String,
  username: String,
  tags: List<Image.Tag>,
  onAction: (ImageViewerUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Column(modifier = modifier) {
  ImageTag(
    name = username,
    icon = Icons.Outlined.Person,
    onClick = { onAction(UsernameClick(userId)) },
  )
  for (tag in tags) {
    ImageTag(
      name = tag.name,
      onClick = { onAction(TagClick(tag)) },
    )
  }
}

private fun ZoomableState.setContentLocation(image: coil3.Image) {
  val imageSize = Size(
    width = image.width.toFloat(),
    height = image.height.toFloat(),
  )
  setContentLocation(scaledInsideAndCenterAligned(imageSize))
}

@Preview
@Composable
private fun ImageViewerScreenPreview() = ImageViewerPreview(
  description = "Looking up at the crux from the second belay",
)

@Preview
@Composable
private fun ImageViewerScreenLongDescriptionPreview() = ImageViewerPreview(
  description = "Topo of the main wall. The left crack is the first pitch and shares its anchor with the route next " +
    "to it. From there, traverse right under the roof to a small ledge with two bolts. The last pitch follows the " +
    "obvious corner to the top. Bring extra slings for the roof, because the rope drags badly over the edge. " +
    "Walk off to the north and follow the cairns back down to the base of the wall.",
)

@Preview
@Composable
private fun ImageViewerScreenNoDescriptionPreview() = ImageViewerPreview(description = null)

@OptIn(ExperimentalCoilApi::class)
@Composable
private fun ImageViewerPreview(description: String?) = OpenBetaTheme {
  val image = Image(
    id = "1",
    url = "",
    username = "madam honda",
    userId = "1",
    description = description,
    tags = listOf(
      Image.Tag(
        id = "1",
        targetId = "1",
        type = Image.Tag.Type.Area,
        name = "Lower Devil's Canyon",
        path = emptyList(),
      ),
    ),
  )
  val previewHandler = AsyncImagePreviewHandler { _, request ->
    val photo = ColorImage(
      color = Color.LightGray.toArgb(),
      width = 1080,
      height = 2400,
    )
    AsyncImagePainter.State.Success(
      painter = photo.asPainter(request.context),
      // Previews only render the first frame, where a crossfade is still almost transparent
      result = SuccessResult(
        image = photo,
        request = request.newBuilder().crossfade(false).build(),
      ),
    )
  }

  CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewHandler) {
    ImageViewerScreen(
      uiState = ImageViewerUiState(
        index = 0,
        images = MutableStateFlow(PagingData.from(listOf(image))),
        uiVisible = true,
        onAction = {},
      ),
    )
  }
}
