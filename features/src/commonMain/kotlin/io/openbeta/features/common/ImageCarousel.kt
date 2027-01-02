package io.openbeta.features.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import coil3.compose.LocalPlatformContext
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.openbeta.data.media.Image
import io.openbeta.data.paging.PagedList
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.filled.AddAPhoto
import io.openbeta.features.common.icons.filled.BrokenImage
import io.openbeta.util.common.log.ImageRequestLogger

private const val LOAD_MORE_THRESHOLD = 5

// TODO: Remove once the Climb and Profile screens use a Paginator
@Composable
internal fun ImageCarousel(
  images: LazyPagingItems<Image>,
  shouldDisplayTags: Boolean,
  canAddImage: Boolean,
  onImageClick: (Int) -> Unit,
  modifier: Modifier = Modifier,
  emptyText: String? = null,
  onTagClick: (Image.Tag) -> Unit = { },
  onAddImageClick: () -> Unit = { },
): Unit = ImageCarousel(
  images = PagedList(
    items = images.itemSnapshotList.items,
    isLoading = images.loadState.refresh is LoadState.Loading,
  ),
  shouldDisplayTags = shouldDisplayTags,
  canAddImage = canAddImage,
  onImageClick = onImageClick,
  modifier = modifier,
  emptyText = emptyText,
  onTagClick = onTagClick,
  onAddImageClick = onAddImageClick,
  // Paging loads the next page when an item near the end is read
  onLoadMore = { images[images.itemCount - 1] },
)

/**
 * A composable to show either a carousel of images or a placeholder if no images are present.
 */
@Suppress("CyclomaticComplexMethod", "ComposeModifierReused")
@Composable
internal fun ImageCarousel(
  images: PagedList<Image>,
  shouldDisplayTags: Boolean,
  canAddImage: Boolean,
  onImageClick: (Int) -> Unit,
  modifier: Modifier = Modifier,
  emptyText: String? = null,
  onTagClick: (Image.Tag) -> Unit = { },
  onAddImageClick: () -> Unit = { },
  onLoadMore: () -> Unit = { },
) = when {
  images.items.isEmpty() && images.isLoading -> ImagePlaceholder(
    modifier = modifier,
  )
  images.items.isEmpty() && canAddImage -> AddImagePlaceholder(
    modifier = modifier,
    text = emptyText,
    onClick = { onAddImageClick() },
  )
  images.items.isEmpty() && !canAddImage -> ImagePlaceholder(
    modifier = modifier,
    text = emptyText,
  )
  // Carousel with one item looks odd, so we use an Image composable here.
  images.items.size == 1 && !canAddImage -> Image(
    modifier = modifier
      .fillMaxSize()
      .clip(RoundedCornerShape(32.dp)),
    image = images.items.first(),
    tagVisible = shouldDisplayTags,
    onClick = { onImageClick(0) },
    onTagClick = { onTagClick(it) },
  )
  else -> {
    val itemCount = if (canAddImage) images.items.size + 1 else images.items.size
    val carouselState = rememberCarouselState(
      initialItem = 0,
      itemCount = { itemCount },
    )
    HorizontalMultiBrowseCarousel(
      modifier = modifier
        .height(250.dp),
      state = carouselState,
      preferredItemWidth = 300.dp,
      itemSpacing = 8.dp,
    ) { index ->
      if (index == itemCount - 1 && canAddImage) {
        AddImagePlaceholder(
          modifier = Modifier
            .fillMaxSize()
            .maskClip(RoundedCornerShape(32.dp)),
          onClick = { onAddImageClick() },
        )
        return@HorizontalMultiBrowseCarousel
      } else {
        ImagePlaceholder(
          modifier = Modifier.fillMaxSize()
            .maskClip(RoundedCornerShape(32.dp)),
        )
      }

      if (index >= images.items.size - LOAD_MORE_THRESHOLD) {
        LaunchedEffect(images.items) { onLoadMore() }
      }

      images.items.getOrNull(index)?.let { image ->
        Image(
          modifier = Modifier
            .fillMaxSize()
            .maskClip(RoundedCornerShape(32.dp)),
          image = image,
          tagVisible = shouldDisplayTags,
          onClick = { onImageClick(index) },
          onTagClick = { onTagClick(it) },
        )
      }
    }
  }
}

@Composable
fun Image(
  image: Image,
  tagVisible: Boolean,
  onClick: () -> Unit,
  onTagClick: (Image.Tag) -> Unit,
  modifier: Modifier = Modifier,
): Unit = Box(
  modifier = modifier
    .fillMaxSize()
    .clickable { onClick() },
) {
  SubcomposeAsyncImage(
    modifier = Modifier.fillMaxSize(),
    loading = { ImagePlaceholder() },
    error = { ImagePlaceholder(icon = Icons.Default.BrokenImage) },
    model = ImageRequest.Builder(LocalPlatformContext.current)
      .data(image.mediumUrl)
      .listener(ImageRequestLogger(image.mediumUrl))
      .crossfade(true)
      .build(),
    contentDescription = null,
    contentScale = ContentScale.Crop,
  )

  if (!tagVisible) return@Box

  getTagToDisplay(image.tags)?.let { tag ->
    ImageTag(
      modifier = Modifier.align(Alignment.BottomStart)
        .padding(horizontal = 12.dp),
      name = tag.name,
      onClick = { onTagClick(tag) },
    )
  }
}

@Composable
private fun AddImagePlaceholder(
  modifier: Modifier = Modifier,
  text: String? = null,
  onClick: () -> Unit,
) = ImagePlaceholder(
  modifier = modifier,
  icon = Icons.Default.AddAPhoto,
  text = text,
  onClick = { onClick() },
)

/*
 * It looks messy to display more than one tag so we need to select which one to display. If there is a single climb tag
 * we can display that. If there are no climb tags or multiple climb tags, this is probably a picture of a wall or crag
 * so we should take the last area tag and display that.
 */
private fun getTagToDisplay(tags: List<Image.Tag>): Image.Tag? {
  val climbTags = tags.filter { it.type == Image.Tag.Type.Climb }
  val areaTags = tags.filter { it.type == Image.Tag.Type.Area }
  return if (climbTags.size == 1) climbTags.first() else areaTags.lastOrNull()
}
