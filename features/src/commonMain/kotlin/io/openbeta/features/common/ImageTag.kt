package io.openbeta.features.common

import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import io.openbeta.data.media.Image
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.outlined.Sell
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.image_tags_more_label
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ImageTag(
  name: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
) = FilterChip(
  modifier = modifier,
  selected = true,
  label = {
    Text(
      text = name,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      color = imageTagContentColor(),
    )
  },
  onClick = { onClick() },
  leadingIcon = {
    Icon(
      imageVector = icon ?: Icons.Outlined.Sell,
      contentDescription = null,
      tint = imageTagContentColor(),
    )
  },
  colors = imageTagColors(),
)

@Composable
internal fun MoreImageTags(
  count: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) = FilterChip(
  modifier = modifier,
  selected = true,
  label = {
    Text(
      text = stringResource(
        Res.string.image_tags_more_label,
        count,
      ),
      maxLines = 1,
      color = imageTagContentColor(),
    )
  },
  onClick = { onClick() },
  colors = imageTagColors(),
)

internal fun List<Image.Tag>.sortedForDisplay() = sortedWith(
  compareBy<Image.Tag> { it.type }
    .thenBy { it.name },
)

@Composable
private fun imageTagContentColor(): Color = MaterialTheme.colorScheme.onSecondaryContainer
  .copy(alpha = 0.75f)

@Composable
private fun imageTagColors(): SelectableChipColors = FilterChipDefaults.filterChipColors()
  .copy(
    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
      .copy(alpha = 0.65f),
  )
