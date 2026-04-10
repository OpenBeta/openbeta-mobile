package io.openbeta.features.imageviewer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.cash.paging.compose.LazyPagingItems
import app.cash.paging.compose.collectAsLazyPagingItems
import coil3.compose.LocalPlatformContext
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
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
import io.openbeta.navigation.Screen
import io.openbeta.util.common.log.ImageRequestLogger
import kotlinx.serialization.Serializable
import me.saket.telephoto.zoomable.EnabledZoomGestures
import me.saket.telephoto.zoomable.ZoomableContentLocation.Companion.scaledInsideAndCenterAligned
import me.saket.telephoto.zoomable.ZoomableState
import me.saket.telephoto.zoomable.rememberZoomableState
import me.saket.telephoto.zoomable.zoomable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data class ImageViewerScreen(
  val id: String,
  val source: String,
  val index: Int,
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<ImageViewerViewModel> {
      parametersOf(
        ImageViewerScreenArgs(
          id = id,
          source = Source.valueOf(source),
          index = index,
        ),
      )
    }

    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val images = viewModel.images.collectAsLazyPagingItems()

    ImageViewerScreenScaffold(
      viewState = viewState,
      images = images,
      onUiAction = viewModel::onUiAction,
    )
  }
}

@Composable
private fun ImageViewerScreenScaffold(
  viewState: ImageViewerViewState,
  images: LazyPagingItems<Image>,
  onUiAction: (ImageViewerUiAction) -> Unit,
) = Scaffold(
  modifier = Modifier.background(Color.Black),
  topBar = { TopAppBar(viewState = viewState, onUiAction = onUiAction) },
) {
  ImageViewerScreenContent(
    viewState = viewState,
    images = images,
    onUiAction = onUiAction,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
  viewState: ImageViewerViewState,
  onUiAction: (ImageViewerUiAction) -> Unit,
) = TopAppBar(
  colors = TopAppBarDefaults.topAppBarColors(
    containerColor = Color.Transparent,
    navigationIconContentColor = Color.White,
  ),
  title = { },
  navigationIcon = {
    AnimatedVisibility(
      visible = viewState.uiVisible,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      BackButton(onUiAction = onUiAction)
    }
  },
)

@Composable
private fun BackButton(onUiAction: (ImageViewerUiAction) -> Unit) {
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
private fun Loading() = Box(
  modifier = Modifier.fillMaxSize(),
  contentAlignment = Alignment.Center,
) {
  CircularProgressIndicator()
}

@Composable
private fun ImageViewerScreenContent(
  viewState: ImageViewerViewState,
  images: LazyPagingItems<Image>,
  onUiAction: (ImageViewerUiAction) -> Unit,
) {
  val pagerState = rememberPagerState(
    initialPage = viewState.index,
    pageCount = { images.itemCount },
  )

  HorizontalPager(
    state = pagerState,
    modifier = Modifier
      .fillMaxSize()
      .background(color = Color.Black),
  ) { page ->
    val image = images[page]

    Box(
      modifier = Modifier.fillMaxSize()
        .clickable(
          interactionSource = null,
          indication = null,
        ) { onUiAction(ScreenClick) },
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
              onClick = { onUiAction(ScreenClick) },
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
          visible = viewState.uiVisible,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          Tags(
            username = image.username,
            userId = image.userId,
            tags = image.tags,
            onUiAction = onUiAction,
          )
        }
      } ?: Loading()
    }
  }
}

@Composable
private fun Tags(
  modifier: Modifier = Modifier,
  userId: String,
  username: String,
  tags: List<Image.Tag>,
  onUiAction: (ImageViewerUiAction) -> Unit,
) = Column(
  modifier = modifier
    .systemBarsPadding()
    .padding(16.dp),
) {
  ImageTag(
    name = username,
    icon = Icons.Outlined.Person,
    onClick = { onUiAction(UsernameClick(userId)) },
  )
  for (tag in tags) {
    ImageTag(
      name = tag.name,
      onClick = { onUiAction(TagClick(tag)) },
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
