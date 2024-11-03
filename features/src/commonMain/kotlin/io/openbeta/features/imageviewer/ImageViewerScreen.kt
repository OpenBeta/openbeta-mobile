package io.openbeta.features.imageviewer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Size.Companion.ORIGINAL
import io.openbeta.navigation.Screen
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data class ImageViewerScreen(
  private val urls: List<String>,
  private val index: Int,
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<ImageViewerViewModel> {
      parametersOf(
        ImageViewerScreenArgs(
          urls = urls,
          index = index,
        ),
      )
    }
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    ImageViewerScreenScaffold(
      viewState = viewState,
      onBackClick = viewModel::onBackClick,
    )
  }
}

@Suppress("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
private fun ImageViewerScreenScaffold(
  viewState: ImageViewerViewState,
  onBackClick: () -> Unit,
) = Scaffold(
  modifier = Modifier.background(Color.Black),
  topBar = {
    TopAppBar(
      onBackClick = { onBackClick() },
    )
  },
) {
  when (viewState) {
    ImageViewerViewState.Loading -> Loading()
    is ImageViewerViewState.Content -> ImageViewerScreenContent(viewState = viewState)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(onBackClick: () -> Unit) = TopAppBar(
  colors = TopAppBarDefaults.topAppBarColors(
    containerColor = Color.Transparent,
    navigationIconContentColor = Color.White,
  ),
  title = { },
  navigationIcon = {
    NavigationButton(
      onClick = { onBackClick() },
    )
  },
)

@Composable
private fun NavigationButton(onClick: () -> Unit) = IconButton(
  onClick = { onClick() },
) {
  Icon(
    imageVector = Icons.AutoMirrored.Default.ArrowBack,
    contentDescription = null,
  )
}

@Composable
private fun Loading() = Box(
  modifier = Modifier.fillMaxSize(),
  contentAlignment = Alignment.Center,
) {
  CircularProgressIndicator()
}

@Composable
private fun ImageViewerScreenContent(viewState: ImageViewerViewState.Content) {
  val pagerState = rememberPagerState(
    initialPage = viewState.index,
    pageCount = { viewState.images.size },
  )

  HorizontalPager(
    state = pagerState,
    modifier = Modifier
      .fillMaxSize()
      .background(color = Color.Black),
  ) { page ->
    val painter = rememberAsyncImagePainter(
      model = ImageRequest.Builder(LocalPlatformContext.current)
        .data(viewState.images[page].url)
        .size(ORIGINAL)
        .crossfade(true)
        .build(),
    )

    if (painter.state.value is AsyncImagePainter.State.Loading) {
      Loading()
    } else {
      Image(
        painter = painter,
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
          .fillMaxSize(),
      )
    }
  }
}
