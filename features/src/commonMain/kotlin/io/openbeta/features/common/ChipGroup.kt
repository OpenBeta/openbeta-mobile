package io.openbeta.features.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.runtime.LaunchedEffect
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
) {
  val state = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex ?: 0)

  LaunchedEffect(state) {
    if (selectedIndex != null) state.scrollToCenter(selectedIndex)
  }

  MultiSelectChipGroup(
    modifier = modifier,
    label = label,
    options = options,
    selectedIndices = setOfNotNull(selectedIndex),
    onOptionClick = onSelectedIndexChange,
    enabled = enabled,
    state = state,
  )
}

private suspend fun LazyListState.scrollToCenter(index: Int) {
  scrollToItem(index)
  val item = layoutInfo.visibleItemsInfo.find { it.index == index } ?: return
  scrollToItem(
    index = index,
    scrollOffset = (item.size - layoutInfo.viewportSize.width) / 2,
  )
}

@Composable
internal fun MultiSelectChipGroup(
  label: @Composable (() -> Unit),
  options: List<String>,
  selectedIndices: Set<Int>,
  onOptionClick: (Int) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  state: LazyListState = rememberLazyListState(),
) = Column(
  modifier = modifier,
  verticalArrangement = Arrangement.spacedBy(4.dp),
) {
  label()
  LazyRow(
    state = state,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    itemsIndexed(options) { index, option ->
      val selected = index in selectedIndices
      FilterChip(
        selected = selected,
        enabled = enabled,
        onClick = { onOptionClick(index) },
        label = { Text(option) },
        leadingIcon = if (selected) {
          { SelectedIcon() }
        } else {
          null
        },
      )
    }
  }
}

@Composable
private fun SelectedIcon() = Icon(
  modifier = Modifier.size(FilterChipDefaults.IconSize),
  imageVector = Icons.Filled.Check,
  contentDescription = null,
  tint = MaterialTheme.colorScheme.onSecondaryContainer,
)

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

@PreviewLightDark
@Composable
private fun MultiSelectChipGroupPreview() = OpenBetaTheme {
  Surface {
    MultiSelectChipGroup(
      modifier = Modifier.padding(16.dp),
      label = { Text("Type") },
      options = listOf("Sport", "Trad", "Aid", "Alpine", "Ice", "Mixed", "Snow"),
      selectedIndices = setOf(0, 1),
      onOptionClick = { },
    )
  }
}
