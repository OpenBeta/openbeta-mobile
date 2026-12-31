package io.openbeta.features.map

import io.openbeta.data.area.Area
import io.openbeta.data.location.Location
import io.openbeta.data.map.CragMapArea

/**
 * The area currently selected on the map.
 *
 * @property area Details of the selected area.
 * @property location Coordinates of the selected area.
 * @property polygon Vertices of the shape to outline on the map, or empty if the area has no outline.
 */
data class CragMapSelection(
  val area: CragMapArea,
  val location: Location,
  val polygon: List<Location>,
)

internal fun Area.toCragMapSelection() = CragMapSelection(
  area = CragMapArea(
    id = id,
    name = name,
    path = path,
    description = description,
    climbs = climbs.map { climb ->
      CragMapArea.Climb(
        name = climb.name,
        grade = climb.grade,
      )
    },
  ),
  location = location,
  // The polygon of a leaf area is only a small box around its coordinates.
  polygon = if (metadata.isLeaf) emptyList() else polygon,
)
