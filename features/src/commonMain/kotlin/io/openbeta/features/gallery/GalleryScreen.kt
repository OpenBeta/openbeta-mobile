package io.openbeta.features.gallery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.cash.paging.compose.LazyPagingItems
import app.cash.paging.compose.collectAsLazyPagingItems
import coil3.compose.LocalPlatformContext
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.openbeta.data.media.Image
import io.openbeta.features.common.ImagePlaceholder
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.filled.Add
import io.openbeta.features.gallery.GalleryUiAction.AddImageClick
import io.openbeta.features.gallery.GalleryUiAction.BackClick
import io.openbeta.features.gallery.GalleryUiAction.ImageClick
import io.openbeta.navigation.Screen
import io.openbeta.util.common.log.ImageRequestLogger
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val CROSS_FADE_DURATION_MS = 200

@Serializable
data class GalleryScreen(
  private val id: String,
  private val source: String,
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<GalleryViewModel> {
      parametersOf(
        GalleryScreenArgs(
          id = id,
          source = Source.valueOf(source),
        ),
      )
    }
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val images = viewModel.images.collectAsLazyPagingItems()

    GalleryScreenContent(
      viewState = viewState,
      images = images,
      onUiAction = viewModel::onUiAction,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GalleryScreenContent(
  viewState: GalleryScreenViewState,
  images: LazyPagingItems<Image>,
  onUiAction: (GalleryUiAction) -> Unit,
) {
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

  val lazyGridState = rememberLazyGridState()
  val isAddImageButtonVisible by remember {
    derivedStateOf {
      (lazyGridState.lastScrolledBackward || lazyGridState.firstVisibleItemIndex == 0) &&
        viewState.addImageButtonVisible
    }
  }

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      TopAppBar(
        onUiAction = onUiAction,
        scrollBehavior = scrollBehavior,
      )
    },
    floatingActionButton = {
      AnimatedVisibility(
        visible = isAddImageButtonVisible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
      ) {
        FloatingActionButton(
          onClick = { onUiAction(AddImageClick) },
        ) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
          )
        }
      }
    },
  ) { padding ->
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      modifier = Modifier.padding(horizontal = 16.dp),
      state = lazyGridState,
      contentPadding = padding,
      verticalArrangement = Arrangement.spacedBy(8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(
        count = images.itemCount,
        key = { index -> images.peek(index)?.hashCode() ?: index },
      ) { index ->
        images[index]?.let {
          Image(
            url = it.url,
            onClick = { onUiAction(ImageClick(index)) },
          )
        } ?: ImagePlaceholder(
          modifier = Modifier.height(200.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
  onUiAction: (GalleryUiAction) -> Unit,
  scrollBehavior: TopAppBarScrollBehavior,
) = TopAppBar(
  title = { },
  navigationIcon = {
    NavigationButton(
      onUiAction = onUiAction,
    )
  },
  scrollBehavior = scrollBehavior,
)

@Composable
private fun NavigationButton(onUiAction: (GalleryUiAction) -> Unit) = IconButton(
  onClick = { onUiAction(BackClick) },
) {
  Icon(
    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
    contentDescription = null,
  )
}

@Composable
private fun Image(
  url: String,
  onClick: () -> Unit,
) {
  val requestedImageSize = with(LocalDensity.current) { 200.dp.roundToPx() }

  SubcomposeAsyncImage(
    modifier = Modifier
      .clip(RoundedCornerShape(32.dp))
      .height(200.dp)
      .clickable { onClick() },
    loading = {
      ImagePlaceholder(
        modifier = Modifier.height(200.dp),
      )
    },
    model = ImageRequest.Builder(LocalPlatformContext.current)
      .data(url)
      .listener(ImageRequestLogger(url))
      .size(requestedImageSize)
      .crossfade(CROSS_FADE_DURATION_MS)
      .build(),
    contentDescription = null,
    contentScale = ContentScale.Crop,
  )
}
