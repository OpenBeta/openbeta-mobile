package io.openbeta.features.map

import androidx.compose.foundation.layout.PaddingValues
import dev.sargunv.maplibrecompose.compose.CameraState
import dev.sargunv.maplibrecompose.core.CameraPosition
import io.github.dellisd.spatialk.geojson.Feature
import io.github.dellisd.spatialk.geojson.Point
import io.github.dellisd.spatialk.geojson.Position
import io.openbeta.data.location.Location
import kotlin.math.max
import kotlin.time.Duration.Companion.seconds

private const val DEFAULT_LAT = 39.50
private const val DEFAULT_LNG = -98.35
private const val DEFAULT_ZOOM = 4.0
private const val DEFAULT_ZOOM_AFTER_LOCATION_LOCK = 10.1
private val MOVE_DURATION = 2.seconds
private val RESET_BEARING_DURATION = 2.seconds

internal val defaultMapCameraPosition = CameraPosition(
  target = Position(
    latitude = DEFAULT_LAT,
    longitude = DEFAULT_LNG,
  ),
  zoom = DEFAULT_ZOOM,
)

internal suspend fun CameraState.resetBearing() = animateTo(
  finalPosition = position.copy(
    bearing = 0.0,
  ),
  duration = RESET_BEARING_DURATION,
)

internal suspend fun CameraState.moveToLocation(
  location: Location,
  padding: PaddingValues = PaddingValues(),
) = moveToPosition(
  position = location.toPosition(),
  padding = padding,
)

internal suspend fun CameraState.moveToPosition(
  position: Position,
  padding: PaddingValues = PaddingValues(),
) = animateTo(
  finalPosition = this.position.copy(
    target = position,
    zoom = max(DEFAULT_ZOOM_AFTER_LOCATION_LOCK, this.position.zoom),
    padding = padding,
  ),
  duration = MOVE_DURATION,
)

private fun Location.toPosition() = Position(
  longitude = longitude,
  latitude = latitude,
)

internal val Feature.position
  get() = (geometry as Point).coordinates
