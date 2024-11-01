package io.openbeta.features.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import co.touchlab.kermit.Logger
import coil3.compose.LocalPlatformContext
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.openbeta.data.media.Image
import kotlinx.collections.immutable.ImmutableList

private val log = Logger.withTag("Images")

/**
 * A composable to show either a carousel of images or a placeholder if no images are present.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Images(
  modifier: Modifier = Modifier,
  images: ImmutableList<Image>,
  shouldDisplayTags: Boolean,
  onImageClick: (Int) -> Unit,
  onTagClick: (Image.Tag) -> Unit = { },
) = if (images.isEmpty()) {
  ImagePlaceholder(
    modifier = modifier,
  )
} else if (images.size == 1) {
  // Carousel with one item looks odd, so we use a normal AsyncImage here.
  Image(
    modifier = modifier
      .fillMaxSize()
      .clip(RoundedCornerShape(32.dp)),
    image = images.first(),
    tagVisible = shouldDisplayTags,
    onClick = { onImageClick(0) },
    onTagClick = { onTagClick(it) },
  )
} else {
  val carouselState = rememberCarouselState(
    initialItem = 0,
    itemCount = { images.size },
  )
  HorizontalMultiBrowseCarousel(
    modifier = modifier
      .height(250.dp),
    state = carouselState,
    preferredItemWidth = 300.dp,
    itemSpacing = 8.dp,
  ) { index ->
    Image(
      modifier = Modifier
        .fillMaxSize()
        .maskClip(RoundedCornerShape(32.dp)),
      image = images[index],
      tagVisible = shouldDisplayTags,
      onClick = { onImageClick(index) },
      onTagClick = { onTagClick(it) },
    )
  }
}

@Composable
private fun Image(
  modifier: Modifier = Modifier,
  image: Image,
  tagVisible: Boolean,
  onClick: () -> Unit,
  onTagClick: (Image.Tag) -> Unit,
) = Box(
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
      .crossfade(true)
      .build(),
    onLoading = { onImageLoading(image.url) },
    onSuccess = { onImageLoadingSuccess(image.url) },
    onError = {
      onImageLoadingError(
        url = image.url,
        error = it.result.throwable,
      )
    },
    contentDescription = null,
    contentScale = ContentScale.Crop,
  )

  if (!tagVisible) return@Box

  getTagToDisplay(image.tags)?.let { tag ->
    Tag(
      modifier = Modifier.align(Alignment.BottomStart)
        .padding(horizontal = 12.dp),
      tag = tag,
      onClick = { onTagClick(tag) },
    )
  }
}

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

@Composable
private fun Tag(
  modifier: Modifier = Modifier,
  tag: Image.Tag,
  onClick: () -> Unit,
) = FilterChip(
  modifier = modifier,
  selected = true,
  label = {
    Text(
      text = tag.name,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      color = MaterialTheme.colorScheme.onSecondaryContainer
        .copy(alpha = 0.75f),
    )
  },
  onClick = { onClick() },
  leadingIcon = {
    Icon(
      imageVector = Icons.Outlined.Sell,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSecondaryContainer
        .copy(alpha = 0.75f),
    )
  },
  colors = FilterChipDefaults.filterChipColors()
    .copy(
      selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
        .copy(alpha = 0.65f),
    ),
)

private fun onImageLoading(url: String) = log.d { "Loading image $url" }

private fun onImageLoadingSuccess(url: String) = log.d { "Done loading image $url" }

private fun onImageLoadingError(
  url: String,
  error: Throwable,
) = log.e(error) { "Error loading image $url" }
