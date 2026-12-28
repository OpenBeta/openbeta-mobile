package io.openbeta.features.home

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.map.CragMapArea

internal val fakeCragMapAreas = sequenceOf(
  CragMapArea(
    id = "2",
    name = "Lower Devil's Canyon",
    path = listOf(
      "USA",
      "Arizona",
      "Central Arizona",
      "Queen Creek Canyon",
      "Lower Devil's Canyon",
    ),
    description = "",
    climbs = emptyList(),
  ),
  CragMapArea(
    id = "1",
    name = "Atlantis South Side",
    path = listOf(
      "USA",
      "Arizona",
      "Central Arizona",
      "Queen Creek Canyon",
      "Atlantis",
      "Atlantis South Side",
    ),
    description = "Small crag just with lots of pockets and deep edges.",
    climbs = listOf(
      CragMapArea.Climb(
        name = "Slap and Tickle",
        grade = "5.11-",
      ),
      CragMapArea.Climb(
        name = "Black and Tan",
        grade = "5.11b/c",
      ),
      CragMapArea.Climb(
        name = "Double Trouble",
        grade = "5.8",
      ),
    ),
  ),
)

internal class CragMapAreaPreviewParameterProvider : PreviewParameterProvider<CragMapArea> {

  override val values = fakeCragMapAreas
}
