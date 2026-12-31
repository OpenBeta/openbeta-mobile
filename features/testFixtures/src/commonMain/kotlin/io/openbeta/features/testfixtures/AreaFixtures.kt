package io.openbeta.features.testfixtures

import io.openbeta.data.area.Area
import io.openbeta.data.grade.GradeContext
import io.openbeta.data.location.Location
import kotlinx.datetime.LocalDate

/**
 * @return an [Area] with no children or climbs.
 */
fun area(
  id: String = "area",
  name: String = "Area",
  description: String = "Description",
  areaLocation: String = "Location",
  path: List<String> = listOf("USA", "Colorado", "Area"),
  ancestorIds: List<String> = listOf("usa", "colorado", "area"),
  polygon: List<Location> = emptyList(),
  climbCount: Area.ClimbCount = climbCount(),
  children: List<Area.Child> = emptyList(),
  climbs: List<Area.Climb> = emptyList(),
  organizations: List<Area.Organization> = emptyList(),
  gradeContext: GradeContext = GradeContext.US,
) = Area(
  id = id,
  metadata = Area.Metadata(
    createdAt = LocalDate(
      year = 2026,
      month = 1,
      day = 1,
    ),
    updatedAt = LocalDate(
      year = 2026,
      month = 1,
      day = 2,
    ),
    isLeaf = children.isEmpty(),
    leftRightIndex = null,
  ),
  name = name,
  description = description,
  areaLocation = areaLocation,
  path = path,
  ancestorIds = ancestorIds,
  gradeMap = emptyMap(),
  location = Location(
    latitude = 40.0,
    longitude = -105.0,
  ),
  polygon = polygon,
  climbCount = climbCount,
  children = children,
  climbs = climbs,
  organizations = organizations,
  imageByteSum = 0,
  gradeContext = gradeContext,
)

/**
 * @return an [Area.ClimbCount] with the given totals.
 */
fun climbCount(
  total: Int = 0,
  bouldering: Int = 0,
) = Area.ClimbCount(
  total = total,
  sport = 0,
  trad = 0,
  tr = 0,
  bouldering = bouldering,
)
