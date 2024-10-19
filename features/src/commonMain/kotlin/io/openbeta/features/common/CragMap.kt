package io.openbeta.features.common

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import io.openbeta.features.BuildKonfig

internal val STYLE_URL = "https://api.maptiler.com/maps/landscape/style.json?key=${BuildKonfig.MAP_TILER_KEY}"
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
  val density = LocalDensity.current
  val attributionPaddingStart = with(density) { 8.dp.roundToPx() }
  val attributionPaddingBottom = WindowInsets.systemBars.getBottom(density)
  val textColor = MaterialTheme.colorScheme.onBackground.toArgb()
  val textHaloColor = MaterialTheme.colorScheme.background.toArgb()
  val textSize = MaterialTheme.typography.bodyLarge.fontSize.value

  val mapStyle = remember {
    MapStyle(
      textColor = textColor,
      textHaloColor = textHaloColor,
      textSize = textSize,
      textHaloWidth = 1f,
      textHaloBlur = .25f,
      attributionPaddingStart = attributionPaddingStart,
      attributionPaddingBottom = attributionPaddingBottom,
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
