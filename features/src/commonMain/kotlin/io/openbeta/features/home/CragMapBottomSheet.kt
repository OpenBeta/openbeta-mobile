package io.openbeta.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import io.openbeta.data.map.CragMapArea
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.crag_map_climbs_header
import openbeta.features.generated.resources.crag_map_description_placeholder
import openbeta.features.generated.resources.crag_map_more_climbs_available_message
import openbeta.features.generated.resources.crag_map_view_area_button_label
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

// How many climbs to render before truncating the list.
private const val MAX_CLIMBS = 10

// If the total climbs is just over the max climbs, we won't truncate, but just render them all. We do this because it
// seems odd to say "And 1 additional climb". At that point we should just display all the climbs.
private const val MAX_CLIMBS_OVERFLOW = 3

@Composable
internal fun CragMapBottomSheet(
  area: CragMapArea,
  onViewAreaClick: (CragMapArea) -> Unit,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier
    .fillMaxWidth()
    .wrapContentHeight()
    .navigationBarsPadding()
    .padding(bottom = 16.dp),
) {
  Text(
    modifier = Modifier.padding(horizontal = 16.dp),
    text = area.path.dropLast(1).joinToString(" / "),
    style = MaterialTheme.typography.bodyLarge,
    maxLines = 3,
    overflow = TextOverflow.Ellipsis,
  )

  Row(
    modifier = Modifier.fillMaxWidth()
      .padding(
        start = 16.dp,
        end = 8.dp,
      ),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      modifier = Modifier.padding(top = 8.dp)
        .weight(
          weight = 1f,
          fill = false,
        ),
      text = area.name,
      style = MaterialTheme.typography.headlineSmall,
    )
    TextButton(
      onClick = { onViewAreaClick(area) },
    ) {
      Text(
        text = stringResource(Res.string.crag_map_view_area_button_label),
        maxLines = 1,
      )
    }
  }

  if (area.description.isNotEmpty()) {
    Text(
      modifier = Modifier.padding(horizontal = 16.dp),
      text = area.description.trimMargin(),
      maxLines = 4,
      overflow = TextOverflow.Ellipsis,
    )
  } else {
    Text(
      modifier = Modifier.padding(horizontal = 16.dp),
      text = stringResource(Res.string.crag_map_description_placeholder),
      style = MaterialTheme.typography.bodyMedium,
    )
  }

  if (area.climbs.isEmpty()) return@Column

  Text(
    modifier = Modifier.padding(
      top = 8.dp,
      start = 16.dp,
      end = 16.dp,
    ),
    text = pluralStringResource(
      resource = Res.plurals.crag_map_climbs_header,
      quantity = area.climbs.size,
      formatArgs = arrayOf(area.climbs.size),
    ),
    style = MaterialTheme.typography.titleLarge,
  )

  val shouldTruncateClimbs = area.climbs.count() > MAX_CLIMBS + MAX_CLIMBS_OVERFLOW
  val numberOfClimbsToDisplay = if (shouldTruncateClimbs) MAX_CLIMBS else area.climbs.count()

  area.climbs
    .take(numberOfClimbsToDisplay)
    .forEach { climb ->
      Text(
        modifier = Modifier.padding(horizontal = 16.dp),
        text = climb.title,
        style = MaterialTheme.typography.bodyMedium,
      )
    }
  if (shouldTruncateClimbs) {
    val remainingClimbs = area.climbs.count() - MAX_CLIMBS
    Text(
      modifier = Modifier.padding(horizontal = 16.dp),
      text = stringResource(
        resource = Res.string.crag_map_more_climbs_available_message,
        formatArgs = arrayOf(remainingClimbs),
      ),
      style = MaterialTheme.typography.titleSmall,
    )
  }
}

@PreviewLightDark
@Composable
private fun CragMapBottomSheetPreview(
  @PreviewParameter(CragMapAreaPreviewParameterProvider::class) cragMapArea: CragMapArea,
) = OpenBetaTheme {
  Surface {
    CragMapBottomSheet(
      area = cragMapArea,
      onViewAreaClick = { },
    )
  }
}
