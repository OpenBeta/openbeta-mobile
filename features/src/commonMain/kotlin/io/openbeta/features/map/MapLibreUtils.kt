
package io.openbeta.features.map

import io.openbeta.data.location.Location
import io.openbeta.location.DeviceLocation
import org.maplibre.compose.camera.CameraAnimation.Ease
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MapState
import org.maplibre.compose.source.GeoJsonData
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position
import kotlin.math.max
import kotlin.time.Duration.Companion.seconds

private const val DEFAULT_LAT = 39.50
private const val DEFAULT_LNG = -98.35
private const val DEFAULT_ZOOM = 4.0
private const val DEFAULT_ZOOM_AFTER_LOCATION_LOCK = 10.1

private val MOVE_DURATION = 2.seconds
private val RESET_BEARING_DURATION = 2.seconds
private val RESET_PITCH_DURATION = 1.seconds

private const val EMPTY_FEATURE_COLLECTION_JSON =
  """{"type":"FeatureCollection","features":[]}"""

internal val emptyFeatureCollection = GeoJsonData.JsonString(EMPTY_FEATURE_COLLECTION_JSON)

internal val defaultMapCameraPosition = CameraPosition(
  center = Position(
    latitude = DEFAULT_LAT,
    longitude = DEFAULT_LNG,
  ),
  zoom = DEFAULT_ZOOM,
)

internal suspend fun MapState.resetBearing() {
  animateCamera(
    update = CameraUpdate(bearing = 0.0),
    animation = Ease {
      duration = RESET_BEARING_DURATION
    },
  )
}

internal suspend fun MapState.resetPitch() {
  // Animating the camera cancels any move in progress, so skip it when the map is already flat.
  if (cameraPosition.pitch == 0.0) return

  animateCamera(
    update = CameraUpdate(pitch = 0.0),
    animation = Ease {
      duration = RESET_PITCH_DURATION
    },
  )
}

internal suspend fun MapState.moveToLocation(location: Location) = moveToPosition(
  position = location.toPosition(),
)

internal suspend fun MapState.moveToPosition(position: Position) = animateCamera(
  update = CameraUpdate(
    center = position,
    zoom = max(
      DEFAULT_ZOOM_AFTER_LOCATION_LOCK,
      cameraPosition.zoom,
    ),
  ),
  animation = Ease {
    duration = MOVE_DURATION
  },
)

private fun Location.toPosition() = Position(
  longitude = longitude,
  latitude = latitude,
)

internal fun DeviceLocation.toPosition() = Position(
  longitude = longitude,
  latitude = latitude,
)

internal fun Position.toLocation() = Location(
  longitude = longitude,
  latitude = latitude,
)

internal val Feature<*, *>.position
  get() = ((geometry ?: error("geometry is null")) as Point).coordinates

val Feature<*, *>.location
  get() = position.toLocation()
