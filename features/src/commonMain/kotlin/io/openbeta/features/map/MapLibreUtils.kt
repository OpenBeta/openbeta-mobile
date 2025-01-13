package io.openbeta.features.map

import dev.sargunv.maplibrecompose.compose.CameraState
import io.github.dellisd.spatialk.geojson.Feature
import io.github.dellisd.spatialk.geojson.Point
import io.github.dellisd.spatialk.geojson.Position
import io.openbeta.data.location.Location
import kotlin.math.max
import kotlin.time.Duration.Companion.seconds

private const val DEFAULT_ZOOM_AFTER_LOCATION_LOCK = 10.1
private val MOVE_DURATION = 2.seconds
private val RESET_BEARING_DURATION = 2.seconds

internal suspend fun CameraState.resetBearing() = animateTo(
  finalPosition = position.copy(
    bearing = 0.0,
  ),
  duration = RESET_BEARING_DURATION,
)

internal suspend fun CameraState.moveToLocation(location: Location) = moveToPosition(location.toPosition())

internal suspend fun CameraState.moveToPosition(position: Position) = animateTo(
  finalPosition = this.position.copy(
    target = position,
    zoom = max(DEFAULT_ZOOM_AFTER_LOCATION_LOCK, this.position.zoom),
  ),
  duration = MOVE_DURATION,
)

private fun Location.toPosition() = Position(
  longitude = longitude,
  latitude = latitude,
)

internal val Feature.position
  get() = (geometry as Point).coordinates
