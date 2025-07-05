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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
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
import co.touchlab.kermit.Logger
import coil3.compose.LocalPlatformContext
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Size.Companion.ORIGINAL
import io.openbeta.data.media.Image
import io.openbeta.features.common.ImagePlaceholder
import io.openbeta.features.common.ImageTag
import io.openbeta.navigation.Screen
import kotlinx.serialization.Serializable
import me.saket.telephoto.zoomable.ZoomableContentLocation
import me.saket.telephoto.zoomable.ZoomableContentLocation.Companion.scaledInsideAndCenterAligned
import me.saket.telephoto.zoomable.ZoomableState
import me.saket.telephoto.zoomable.rememberZoomableState
import me.saket.telephoto.zoomable.zoomable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val LocalActionHandler = compositionLocalOf<ImageViewerActionHandler> { object : ImageViewerActionHandler {} }

private val log = Logger.withTag("ImageViewerScreen")

@Serializable
data class ImageViewerScreen(
  val id: String,
  val source: Source,
  val index: Int,
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<ImageViewerViewModel> {
      parametersOf(
        ImageViewerScreenArgs(
          id = id,
          source = source,
          index = index,
        ),
      )
    }
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val images = viewModel.imageFlow.collectAsLazyPagingItems()

    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      ImageViewerScreenScaffold(
        viewState = viewState,
        images = images,
      )
    }
  }
}

@Suppress("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
private fun ImageViewerScreenScaffold(
  viewState: ImageViewerViewState,
  images: LazyPagingItems<Image>,
) = Scaffold(
  modifier = Modifier.background(Color.Black),
  topBar = { TopAppBar(viewState = viewState) },
) {
  ImageViewerScreenContent(
    viewState = viewState,
    images = images,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(viewState: ImageViewerViewState) = TopAppBar(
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
      BackButton()
    }
  },
)

@Composable
private fun BackButton() {
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = { actionHandler.onBackClick() },
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Default.ArrowBack,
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
) {
  val pagerState = rememberPagerState(
    initialPage = viewState.index,
    pageCount = { images.itemCount },
  )
  val actionHandler = LocalActionHandler.current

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
        ) { actionHandler.onScreenClick() },
      contentAlignment = Alignment.Center,
    ) {
      val zoomableState = rememberZoomableState()
      var zoomEnabled by remember { mutableStateOf(false) }
      image?.let {
        SubcomposeAsyncImage(
          modifier = Modifier.fillMaxSize()
            .zoomable(
              enabled = zoomEnabled,
              state = zoomableState,
              onClick = { actionHandler.onScreenClick() },
            ),
          loading = { Loading() },
          error = { ImagePlaceholder(icon = Icons.Default.BrokenImage) },
          model = ImageRequest.Builder(LocalPlatformContext.current)
            .data(image.url)
            .size(ORIGINAL)
            .crossfade(true)
            .build(),
          onLoading = { onImageLoading(image.url) },
          onSuccess = {
            zoomableState.setContentLocation(it.result.image)
            zoomEnabled = true
            onImageLoadingSuccess(image.url)
          },
          onError = {
            onImageLoadingError(
              url = image.url,
              error = it.result.throwable,
            )
          },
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
            tags = image.tags,
          )
        }
      } ?: Loading()
    }
  }
}

@Composable
private fun Tags(
  modifier: Modifier = Modifier,
  username: String,
  tags: List<Image.Tag>,
) = Column(
  modifier = modifier
    .systemBarsPadding()
    .padding(16.dp),
) {
  val actionHandler = LocalActionHandler.current
  ImageTag(
    name = username,
    icon = Icons.Outlined.Person,
    onClick = { actionHandler.onUsernameClick(username) },
  )
  for (tag in tags) {
    ImageTag(
      name = tag.name,
      onClick = { actionHandler.onTagClick(tag) },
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

private fun onImageLoading(url: String) = log.d { "Loading image $url" }

private fun onImageLoadingSuccess(url: String) = log.d { "Done loading image $url" }

private fun onImageLoadingError(
  url: String,
  error: Throwable,
) = log.e(error) { "Error loading image $url" }
