package io.openbeta.features.map

import io.openbeta.data.location.Location
import org.maplibre.spatialk.geojson.Polygon
import org.maplibre.spatialk.geojson.Position
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val VERTEX_COUNT = 120
private const val PADDING_RATIO = 0.1
private const val RADIANS_PER_DEGREE = PI / 180

/**
 * Convex polygon with rounded corners that surrounds these locations, padded in proportion to their extent.
 *
 * Each vertex is the location farthest in one direction, moved outward by the padding. Sweeping that direction around a
 * full circle traces an arc around every corner.
 *
 * @return the polygon, or null if there are no locations.
 */
internal fun List<Location>.toRoundedPolygon(): Polygon? {
  if (isEmpty()) return null

  val south = minOf { it.latitude }
  val north = maxOf { it.latitude }
  val width = maxOf { it.longitude } - minOf { it.longitude }

  // A degree of longitude gets shorter away from the equator, which would squash the arcs.
  val longitudeScale = cos((south + north) / 2 * RADIANS_PER_DEGREE)
  val padding = PADDING_RATIO * hypot(
    x = width * longitudeScale,
    y = north - south,
  )

  val vertices = List(VERTEX_COUNT) { index ->
    val angle = 2 * PI * index / VERTEX_COUNT
    val x = cos(angle)
    val y = sin(angle)
    val farthest = maxBy { it.longitude * longitudeScale * x + it.latitude * y }
    Position(
      longitude = farthest.longitude + padding * x / longitudeScale,
      latitude = farthest.latitude + padding * y,
    )
  }
  return Polygon(listOf(vertices.plusElement(vertices.first())))
}
