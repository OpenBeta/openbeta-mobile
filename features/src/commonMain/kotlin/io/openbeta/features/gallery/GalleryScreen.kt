package io.openbeta.features.gallery

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import app.cash.paging.compose.LazyPagingItems
import app.cash.paging.compose.collectAsLazyPagingItems
import coil3.compose.LocalPlatformContext
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.openbeta.data.media.Image
import io.openbeta.features.common.ImagePlaceholder
import io.openbeta.features.common.ImageRequestLogger
import io.openbeta.navigation.Screen
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val CROSS_FADE_DURATION_MS = 200

@Serializable
data class GalleryScreen(
  private val id: String,
  private val source: Source,
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<GalleryViewModel> {
      parametersOf(
        GalleryScreenArgs(
          id = id,
          source = source,
        ),
      )
    }
    val lazyPagingImages = viewModel.imageFlow.collectAsLazyPagingItems()

    GalleryScreenContent(
      images = lazyPagingImages,
      onBackClick = viewModel::onBackClick,
      onImageClick = viewModel::onImageClick,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GalleryScreenContent(
  images: LazyPagingItems<Image>,
  onBackClick: () -> Unit,
  onImageClick: (Int) -> Unit,
) {
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      TopAppBar(
        onBackClick = { onBackClick() },
        scrollBehavior = scrollBehavior,
      )
    },
  ) { padding ->
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      modifier = Modifier.padding(horizontal = 16.dp),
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
            onClick = { onImageClick(index) },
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
  onBackClick: () -> Unit,
  scrollBehavior: TopAppBarScrollBehavior,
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
private fun NavigationButton(onClick: () -> Unit) = IconButton(
  onClick = { onClick() },
) {
  Icon(
    imageVector = Icons.AutoMirrored.Default.ArrowBack,
    contentDescription = null,
  )
}

@Composable
private fun Image(
  url: String,
  onClick: (String) -> Unit,
) {
  val requestedImageSize = with(LocalDensity.current) { 200.dp.roundToPx() }

  SubcomposeAsyncImage(
    modifier = Modifier
      .clip(RoundedCornerShape(32.dp))
      .height(200.dp)
      .clickable { onClick(url) },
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
