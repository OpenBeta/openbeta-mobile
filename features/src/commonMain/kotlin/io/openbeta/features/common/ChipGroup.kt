package io.openbeta.features.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.openbeta.data.grade.YdsGrade
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.filled.Check
import io.openbeta.ui.common.theme.OpenBetaTheme

@Composable
internal fun ChipGroup(
  label: @Composable (() -> Unit),
  options: List<String>,
  selectedIndex: Int?,
  onSelectedIndexChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) = Column(
  modifier = modifier,
  verticalArrangement = Arrangement.spacedBy(4.dp),
) {
  label()
  LazyRow(
    state = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex ?: 0),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    itemsIndexed(options) { index, option ->
      FilterChip(
        selected = index == selectedIndex,
        enabled = enabled,
        onClick = { onSelectedIndexChange(index) },
        label = { Text(option) },
        leadingIcon = {
          AnimatedVisibility(visible = index == selectedIndex) {
            Icon(
              modifier = Modifier.size(FilterChipDefaults.IconSize),
              imageVector = Icons.Filled.Check,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        },
      )
    }
  }
}

@PreviewLightDark
@Composable
private fun ChipGroupPreview() = OpenBetaTheme {
  Surface {
    ChipGroup(
      modifier = Modifier.padding(16.dp),
      label = { Text("Grade") },
      options = YdsGrade.entries.map { it.displayName },
      selectedIndex = 2,
      onSelectedIndexChange = { },
    )
  }
}
