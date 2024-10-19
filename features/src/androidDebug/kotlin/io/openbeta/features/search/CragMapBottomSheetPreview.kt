package io.openbeta.features.search

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.map.CragMapArea
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.collections.immutable.persistentListOf

internal val fakeCragMapAreas = sequenceOf(
  CragMapArea(
    id = "2",
    name = "Lower Devil's Canyon",
    path = persistentListOf(
      "USA",
      "Arizona",
      "Central Arizona",
      "Queen Creek Canyon",
      "Lower Devil's Canyon",
    ),
    description = "",
    climbs = persistentListOf(),
  ),
  CragMapArea(
    id = "1",
    name = "Atlantis South Side",
    path = persistentListOf(
      "USA",
      "Arizona",
      "Central Arizona",
      "Queen Creek Canyon",
      "Atlantis",
      "Atlantis South Side",
    ),
    description = "Small crag just with lots of pockets and deep edges.",
    climbs = persistentListOf(
      CragMapArea.Climb(
        name = "Slap and Tickle",
        grade = CragMapArea.Climb.Grade(
          yds = "5.11-",
          vScale = null,
        ),
        discipline = CragMapArea.Climb.Discipline(
          bouldering = null,
        ),
      ),
      CragMapArea.Climb(
        name = "Black and Tan",
        grade = CragMapArea.Climb.Grade(
          yds = "5.11b/c",
          vScale = null,
        ),
        discipline = CragMapArea.Climb.Discipline(
          bouldering = null,
        ),
      ),
      CragMapArea.Climb(
        name = "Double Trouble",
        grade = CragMapArea.Climb.Grade(
          yds = "5.8",
          vScale = null,
        ),
        discipline = CragMapArea.Climb.Discipline(
          bouldering = null,
        ),
      ),
    ),
  ),
)

private class CragMapAreaParameterProvider : PreviewParameterProvider<CragMapArea> {

  override val values = fakeCragMapAreas
}

@PreviewLightDark
@Composable
private fun CragMapBottomSheetPreview(
  @PreviewParameter(CragMapAreaParameterProvider::class) cragMapArea: CragMapArea,
) = OpenBetaTheme {
  Surface {
    CragMapBottomSheet(
      area = cragMapArea,
      onNameClicked = { },
    )
  }
}
