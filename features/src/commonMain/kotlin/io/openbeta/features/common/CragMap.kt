package io.openbeta.features.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import io.openbeta.features.BuildKonfig

internal val STYLE_URL = "https://api.maptiler.com/maps/ef81a56f-d3df-4d66-b14c-d8fd94e821d9/style.json" +
  "?key=${BuildKonfig.MAP_TILER_KEY}"
internal const val TILESET_SPEC = "2.1.0"
internal const val CRAG_TILESET_URL = "https://maptiles.openbeta.io/crags/{z}/{x}/{y}.pbf"
internal const val CRAG_LAYER_ID = "crags"
internal const val CRAGS_SOURCE_ID = "crags-source"
internal const val DEFAULT_LAT = 39.50
internal const val DEFAULT_LNG = -98.35
internal const val DEFAULT_ZOOM = 4.0
internal const val DEFAULT_CURRENT_AFTER_LOCATION_LOCK = 10.0
internal const val LOCATION_UPDATE_INTERVAL_MS = 1000L

@Composable
internal fun CragMap(
  modifier: Modifier,
  displayCurrentLocation: Boolean,
  onAreaClicked: (String) -> Unit,
) {
  val textColor = MaterialTheme.colorScheme.onBackground.toArgb()
  val textHaloColor = MaterialTheme.colorScheme.background.toArgb()
  val textSize = MaterialTheme.typography.bodyLarge.fontSize.value

  val mapStyle = remember {
    MapStyle(
      labelColor = textColor,
      labelHaloColor = textHaloColor,
      labelTextSize = textSize,
      labelHaloWidth = 1f,
      labelHaloBlur = .25f,
      minZoom = 3.0,
    )
  }

  MapView(
    modifier = modifier,
    mapStyle = mapStyle,
    displayCurrentLocation = displayCurrentLocation,
    onAreaClicked = { onAreaClicked(it) },
  )
}
