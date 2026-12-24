package io.openbeta.features.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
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
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.filled.AddAPhoto
import io.openbeta.features.common.icons.filled.BrokenImage
import io.openbeta.util.common.log.ImageRequestLogger

/**
 * A composable to show either a carousel of images or a placeholder if no images are present.
 */
@Suppress("CyclomaticComplexMethod", "ComposeModifierReused")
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
) = when {
  images.itemCount == 0 && images.loadState.refresh is LoadState.Loading -> ImagePlaceholder(
    modifier = modifier,
  )
  images.itemCount == 0 && canAddImage -> AddImagePlaceholder(
    modifier = modifier,
    text = emptyText,
    onClick = { onAddImageClick() },
  )
  images.itemCount == 0 && !canAddImage -> ImagePlaceholder(
    modifier = modifier,
    text = emptyText,
  )
  // Carousel with one item looks odd, so we use an Image composable here.
  images.itemCount == 1 && !canAddImage -> images[0]?.let { image ->
    Image(
      modifier = modifier
        .fillMaxSize()
        .clip(RoundedCornerShape(32.dp)),
      image = image,
      tagVisible = shouldDisplayTags,
      onClick = { onImageClick(0) },
      onTagClick = { onTagClick(it) },
    )
  } ?: ImagePlaceholder(
    modifier = modifier.fillMaxSize(),
  )
  else -> {
    val itemCount = if (canAddImage) images.itemCount + 1 else images.itemCount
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

      images[index]?.let { image ->
        Image(
          modifier = Modifier
            .fillMaxSize()
            .maskClip(RoundedCornerShape(32.dp)),
          image = image,
          tagVisible = shouldDisplayTags,
          onClick = { onImageClick(index) },
          onTagClick = { onTagClick(it) },
        )
      } ?: ImagePlaceholder(
        modifier = Modifier.fillMaxSize()
          .maskClip(RoundedCornerShape(32.dp)),
      )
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
      .data(image.url)
      .listener(ImageRequestLogger(image.url))
      .crossfade(true)
      .build(),
    contentDescription = null,
    contentScale = ContentScale.Crop,
  )

  if (!tagVisible) return@Box

  getTagToDisplay(image.tags)?.let { tag ->
    Row(
      modifier = Modifier.align(Alignment.BottomStart)
        .padding(horizontal = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ImageTag(
        modifier = Modifier.weight(
          weight = 1f,
          fill = false,
        ),
        name = tag.name,
        onClick = { onTagClick(tag) },
      )
      if (image.tags.size > 1) {
        MoreImageTags(
          count = image.tags.size - 1,
          onClick = { onClick() },
        )
      }
    }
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
