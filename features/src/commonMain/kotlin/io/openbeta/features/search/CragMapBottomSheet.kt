package io.openbeta.features.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.openbeta.data.map.CragMapArea
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.crag_map_climbs_header
import openbeta.features.generated.resources.crag_map_description_placeholder
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CragMapBottomSheet(
  modifier: Modifier = Modifier,
  area: CragMapArea,
  onNameClicked: (String) -> Unit,
) = Column(
  modifier = modifier
    .wrapContentHeight()
    .navigationBarsPadding()
    .padding(
      start = 16.dp,
      end = 16.dp,
      bottom = 16.dp,
    ),
) {
  Text(
    text = area.path.dropLast(1).joinToString(" / "),
    style = MaterialTheme.typography.bodyLarge,
    maxLines = 3,
    overflow = TextOverflow.Ellipsis,
  )

  Text(
    modifier = Modifier.clickable { onNameClicked(area.id) },
    text = area.name,
    style = MaterialTheme.typography.headlineMedium,
  )

  if (area.description.isNotEmpty()) {
    Text(
      text = area.description,
      maxLines = 3,
      overflow = TextOverflow.Ellipsis,
    )
  } else {
    Text(
      text = stringResource(Res.string.crag_map_description_placeholder),
      style = MaterialTheme.typography.bodyMedium,
    )
  }

  if (area.climbs.isEmpty()) return@Column

  Text(
    modifier = Modifier.padding(top = 8.dp),
    text = pluralStringResource(
      resource = Res.plurals.crag_map_climbs_header,
      quantity = area.climbs.size,
      formatArgs = arrayOf(area.climbs.size),
    ),
    style = MaterialTheme.typography.titleLarge,
  )

  area.climbs.forEach { climb ->
    Text(
      text = climb.title,
      style = MaterialTheme.typography.bodyMedium,
    )
  }
}
