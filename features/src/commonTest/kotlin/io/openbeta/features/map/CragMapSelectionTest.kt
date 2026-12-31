package io.openbeta.features.map

import io.openbeta.data.area.Area
import io.openbeta.data.location.Location
import io.openbeta.features.testfixtures.area
import kotlin.test.Test
import kotlin.test.assertEquals

private val polygon = listOf(
  Location(
    latitude = 40.0,
    longitude = -105.0,
  ),
)

class CragMapSelectionTest {

  @Test
  fun parentAreaHasPolygon() {
    val child = Area.Child(
      id = "child",
      name = "Child",
      totalClimbs = 0,
      numberOfChildren = 0,
      leftRightIndex = null,
    )
    val area = area(
      polygon = polygon,
      children = listOf(child),
    )

    assertEquals(polygon, area.toCragMapSelection().polygon)
  }

  @Test
  fun leafAreaHasNoPolygon() {
    assertEquals(emptyList(), area(polygon = polygon).toCragMapSelection().polygon)
  }
}
