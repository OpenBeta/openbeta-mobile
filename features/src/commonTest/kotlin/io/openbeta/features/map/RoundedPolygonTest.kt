package io.openbeta.features.map

import io.openbeta.data.location.Location
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val TOLERANCE = 1e-6

class RoundedPolygonTest {

  @Test
  fun noLocationsHaveNoPolygon() {
    assertNull(emptyList<Location>().toRoundedPolygon())
  }

  @Test
  fun polygonIsPaddedOnEverySide() {
    val vertices = square(centerLatitude = 0.0).roundedVertices()
    val padding = 0.05 * 0.1 * sqrt(2.0)

    assertEquals(-0.05 - padding, vertices.minOf { it.latitude }, TOLERANCE)
    assertEquals(0.05 + padding, vertices.maxOf { it.latitude }, TOLERANCE)
    assertEquals(-padding, vertices.minOf { it.longitude }, TOLERANCE)
    assertEquals(0.1 + padding, vertices.maxOf { it.longitude }, TOLERANCE)
  }

  @Test
  fun paddingOfLargeAreaIsLimited() {
    val vertices = square(
      centerLatitude = 0.0,
      size = 1.0,
    ).roundedVertices()
    val padding = 3 / 111.2

    assertEquals(-0.5 - padding, vertices.minOf { it.latitude }, TOLERANCE)
    assertEquals(0.5 + padding, vertices.maxOf { it.latitude }, TOLERANCE)
    assertEquals(-padding, vertices.minOf { it.longitude }, TOLERANCE)
    assertEquals(1 + padding, vertices.maxOf { it.longitude }, TOLERANCE)
  }

  @Test
  fun cornersAreRounded() {
    val padding = 0.05 * 0.1 * sqrt(2.0)
    val cornerVertices = square(centerLatitude = 0.0).roundedVertices()
      .filter { it.longitude > 0.1 && it.latitude > 0.05 }

    assertTrue(cornerVertices.size > 10)
    cornerVertices.forEach { vertex ->
      assertEquals(padding, hypot(vertex.longitude - 0.1, vertex.latitude - 0.05), TOLERANCE)
    }
  }

  @Test
  fun paddingIsWiderInDegreesOfLongitudeAwayFromTheEquator() {
    val vertices = square(centerLatitude = 60.0).roundedVertices()
    val latitudePadding = vertices.maxOf { it.latitude } - 60.05
    val longitudePadding = vertices.maxOf { it.longitude } - 0.1

    assertEquals(2 * latitudePadding, longitudePadding, TOLERANCE)
  }

  private fun square(
    centerLatitude: Double,
    size: Double = 0.1,
  ) = listOf(
    Location(
      latitude = centerLatitude - size / 2,
      longitude = 0.0,
    ),
    Location(
      latitude = centerLatitude + size / 2,
      longitude = 0.0,
    ),
    Location(
      latitude = centerLatitude + size / 2,
      longitude = size,
    ),
    Location(
      latitude = centerLatitude - size / 2,
      longitude = size,
    ),
  )

  private fun List<Location>.roundedVertices() = assertNotNull(toRoundedPolygon()).coordinates.single()
}
