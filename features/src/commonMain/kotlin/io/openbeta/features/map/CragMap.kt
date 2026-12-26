package io.openbeta.features.map

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import io.openbeta.features.map.MapEvent.ResetBearing
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import org.koin.compose.koinInject
import org.maplibre.compose.camera.CameraConstraints
import org.maplibre.compose.interaction.GestureOptions
import org.maplibre.compose.map.MapUiOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.material3.DisappearingScaleBar
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun CragMap(
  satelliteEnabled: Boolean,
  modifier: Modifier = Modifier,
) = BoxWithConstraints(modifier = modifier) {
  // Maps are not supported in previews, so render nothing instead.
  if (LocalInspectionMode.current) return@BoxWithConstraints

  val mapController = koinInject<MapController>()
  val cragMapState = LocalCragMapState.current
  val mapState = cragMapState.mapState
  val selectedFeature by cragMapState.selectedFeature
  val terrainEnabled = isTerrainEnabled(satelliteEnabled)

  val textColor = getTextColor(satelliteEnabled = satelliteEnabled)
  val haloColor = getTextHaloColor(satelliteEnabled = satelliteEnabled)
  val mapLoadColor = getMapLoadColor(satelliteEnabled = satelliteEnabled)

  LaunchedEffect(selectedFeature) {
    selectedFeature?.let { mapState.moveToPosition(it.position) }
  }

  LaunchedEffect(terrainEnabled) {
    if (!terrainEnabled) mapState.resetPitch()
  }

  LaunchedEffect(Unit) {
    mapController.mapEvents.collect { event ->
      supervisorScope {
        launch {
          when (event) {
            ResetBearing -> mapState.resetBearing()
            is MapEvent.CenterOnLocation -> mapState.moveToLocation(event.location)
          }
        }
      }
    }
  }

  // Offset for centering the camera on a feature to account for the bottom sheet.
  val cameraOffset = with(LocalDensity.current) {
    (constraints.maxHeight * .4f).toDp()
  }

  MaplibreMap(
    modifier = Modifier.fillMaxSize(),
    state = mapState,
    cameraConstraints = CameraConstraints(CameraConstraints.Fixed) {
      minZoom = 3.0
      maxZoom = 20.0
    },
    gestureOptions = GestureOptions {
      pitch { enabled = terrainEnabled }
    },
    viewportInsets = PaddingValues(
      bottom = cameraOffset,
    ),
    uiOptions = MapUiOptions { loadColor = mapLoadColor },
    overlay = {},
  )

  DisappearingScaleBar(
    modifier = Modifier.align(Alignment.BottomStart)
      .navigationBarsPadding()
      .padding(16.dp),
    color = textColor,
    haloColor = haloColor,
    metersPerDp = { mapState.viewport?.metersPerDpAtCenter() ?: 0.0 },
    zoom = { mapState.cameraPosition.zoom },
    visibilityDuration = 10.seconds,
  )
}
