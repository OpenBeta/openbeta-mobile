package io.openbeta.features.imageviewer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Size.Companion.ORIGINAL
import io.openbeta.data.media.Image
import io.openbeta.features.common.ImageTag
import io.openbeta.navigation.Screen
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val LocalActionHandler = compositionLocalOf<ImageViewerActionHandler> { object : ImageViewerActionHandler {} }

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

    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      ImageViewerScreenScaffold(viewState = viewState)
    }
  }
}

@Suppress("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
private fun ImageViewerScreenScaffold(viewState: ImageViewerViewState) = Scaffold(
  modifier = Modifier.background(Color.Black),
  topBar = {
    TopAppBar()
  },
) {
  when (viewState) {
    ImageViewerViewState.Loading -> Loading()
    is ImageViewerViewState.Content -> ImageViewerScreenContent(viewState = viewState)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar() = TopAppBar(
  colors = TopAppBarDefaults.topAppBarColors(
    containerColor = Color.Transparent,
    navigationIconContentColor = Color.White,
  ),
  title = { },
  navigationIcon = { BackButton() },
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
    val image = viewState.images[page]
    val painter = rememberAsyncImagePainter(
      model = ImageRequest.Builder(LocalPlatformContext.current)
        .data(image.url)
        .size(ORIGINAL)
        .crossfade(true)
        .build(),
    )

    Box(modifier = Modifier.fillMaxSize()) {
      if (painter.state.value is AsyncImagePainter.State.Loading) {
        Loading()
      } else {
        Image(
          modifier = Modifier.fillMaxSize(),
          painter = painter,
          contentDescription = null,
          contentScale = ContentScale.Fit,
        )
        Tags(
          modifier = Modifier.align(Alignment.BottomStart),
          username = image.username,
          tags = image.tags,
        )
      }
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
