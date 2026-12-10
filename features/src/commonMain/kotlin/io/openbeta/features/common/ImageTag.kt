package io.openbeta.features.common

import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.outlined.Sell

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
      color = MaterialTheme.colorScheme.onSecondaryContainer
        .copy(alpha = 0.75f),
    )
  },
  onClick = { onClick() },
  leadingIcon = {
    Icon(
      imageVector = icon ?: Icons.Outlined.Sell,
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
