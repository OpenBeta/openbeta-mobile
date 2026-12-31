package io.openbeta.features.map

import io.openbeta.data.location.Location
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val TOLERANCE = 1e-3

class RoundedPolygonTest {

  @Test
  fun noLocationsHaveNoPolygon() {
    assertNull(emptyList<Location>().toRoundedPolygon())
  }

  @Test
  fun polygonIsPaddedOnEverySide() {
    val vertices = square(south = -0.5).roundedVertices()
    val padding = 0.1 * sqrt(2.0)

    assertEquals(-0.5 - padding, vertices.minOf { it.latitude }, TOLERANCE)
    assertEquals(0.5 + padding, vertices.maxOf { it.latitude }, TOLERANCE)
    assertEquals(-padding, vertices.minOf { it.longitude }, TOLERANCE)
    assertEquals(1 + padding, vertices.maxOf { it.longitude }, TOLERANCE)
  }

  @Test
  fun cornersAreRounded() {
    val padding = 0.1 * sqrt(2.0)
    val cornerVertices = square(south = -0.5).roundedVertices().filter { it.longitude > 1 && it.latitude > 0.5 }

    assertTrue(cornerVertices.size > 10)
    cornerVertices.forEach { vertex ->
      assertEquals(padding, hypot(vertex.longitude - 1, vertex.latitude - 0.5), TOLERANCE)
    }
  }

  @Test
  fun paddingIsWiderInDegreesOfLongitudeAwayFromTheEquator() {
    val vertices = square(south = 59.5).roundedVertices()
    val latitudePadding = vertices.maxOf { it.latitude } - 60.5
    val longitudePadding = vertices.maxOf { it.longitude } - 1

    assertEquals(2 * latitudePadding, longitudePadding, TOLERANCE)
  }

  private fun square(south: Double) = listOf(
    Location(
      latitude = south,
      longitude = 0.0,
    ),
    Location(
      latitude = south + 1,
      longitude = 0.0,
    ),
    Location(
      latitude = south + 1,
      longitude = 1.0,
    ),
    Location(
      latitude = south,
      longitude = 1.0,
    ),
  )

  private fun List<Location>.roundedVertices() = assertNotNull(toRoundedPolygon()).coordinates.single()
}
