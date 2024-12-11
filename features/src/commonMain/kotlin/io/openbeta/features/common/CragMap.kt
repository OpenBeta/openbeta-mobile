package io.openbeta.features.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.data.settings.Theme
import io.openbeta.features.BuildKonfig
import org.koin.compose.koinInject

internal val STYLE_URL_LIGHT = "https://api.maptiler.com/maps/3997c0df-f765-45fa-ae47-f3988aca8cd0/style.json" +
  "?key=${BuildKonfig.MAP_TILER_KEY}"
internal val STYLE_URL_DARK = "https://api.maptiler.com/maps/c3a43774-ad98-490c-9668-2f93edc39a53/style.json" +
  "?key=${BuildKonfig.MAP_TILER_KEY}"
internal val STYLE_URL_SATELLITE = "https://api.maptiler.com/maps/38310582-6b9c-499e-950d-87ec78e4d7b6/style.json" +
  "?key=${BuildKonfig.MAP_TILER_KEY}"
internal const val TILESET_SPEC = "2.1.0"
internal const val TILESET_MIN_ZOOM = 0f
internal const val TILESET_MAX_ZOOM = 11f
internal const val CRAG_TILESET_URL = "https://maptiles.openbeta.io/crags/{z}/{x}/{y}.pbf"
internal const val CRAG_LAYER_ID = "crags"
internal const val CRAGS_SOURCE_ID = "crags-source"
internal const val DEFAULT_LAT = 39.50
internal const val DEFAULT_LNG = -98.35
internal const val DEFAULT_ZOOM = 4.0
internal const val DEFAULT_ZOOM_AFTER_LOCATION_LOCK = 10.1
internal const val LOCATION_UPDATE_INTERVAL_MS = 10_000L
internal const val CAMERA_ANIMATION_MS = 2_000

@Composable
internal fun CragMap(
  modifier: Modifier,
  displayCurrentLocation: Boolean,
  onAreaClicked: (String) -> Unit,
  onBearingChange: (Double) -> Unit,
) {
  // Maps are not supported in previews, so render nothing instead.
  if (LocalInspectionMode.current) {
    Box(modifier = modifier)
    return
  }

  val themeSettingsRepository = koinInject<SettingsRepository>()
  val mapSettingsRepository = koinInject<MapSettingsRepository>()
  val theme by themeSettingsRepository.theme.collectAsState()
  val satelliteEnabled by mapSettingsRepository.satelliteEnabled.collectAsState()

  val styleUrl = getMapStyleUrl(
    theme = theme,
    satelliteEnabled = satelliteEnabled,
  )
  val textColor = getTextColor(
    theme = theme,
    satelliteEnabled = satelliteEnabled,
  ).toArgb()
  val textHaloColor = getTextHaloColor(
    theme = theme,
    satelliteEnabled = satelliteEnabled,
  ).toArgb()
  val textSize = MaterialTheme.typography.bodyMedium.fontSize.value
  val scaleBarTextSize = MaterialTheme.typography.bodySmall.fontSize
  val density = LocalDensity.current

  val mapStyle = MapStyle(
    styleUrl = styleUrl,
    labelColor = textColor,
    labelHaloColor = textHaloColor,
    labelTextSize = textSize,
    labelHaloWidth = 1f,
    labelHaloBlur = .25f,
    minZoom = 3.0,
    scaleBarTextSize = with(density) { scaleBarTextSize.toPx() },
    scaleBarMarginBottom = WindowInsets.navigationBars.getBottom(density) + with(density) { 16.dp.toPx() },
    scaleBarMarginStart = with(density) { 16.dp.toPx() },
  )

  MapView(
    modifier = modifier,
    mapStyle = mapStyle,
    displayCurrentLocation = displayCurrentLocation,
    onAreaClicked = { onAreaClicked(it) },
    onBearingChange = { onBearingChange(it) },
  )
}

/*
 * We need to force dark theme colors if the map is in satellite mode for better visibility. There's no easy way to grab
 * dark colors directly, so we just check for dark mode grab the inverse the color if necessary.
 */
@Composable
private fun getTextColor(
  theme: Theme,
  satelliteEnabled: Boolean,
) = when {
  !satelliteEnabled -> MaterialTheme.colorScheme.onBackground
  theme == Theme.Dark || (theme == Theme.System && isSystemInDarkTheme()) -> MaterialTheme.colorScheme.onBackground
  else -> MaterialTheme.colorScheme.background
}

@Composable
private fun getTextHaloColor(
  theme: Theme,
  satelliteEnabled: Boolean,
) = when {
  !satelliteEnabled -> MaterialTheme.colorScheme.background
  theme == Theme.Dark || (theme == Theme.System && isSystemInDarkTheme()) -> MaterialTheme.colorScheme.background
  else -> MaterialTheme.colorScheme.onBackground
}

@Composable
private fun getMapStyleUrl(
  theme: Theme,
  satelliteEnabled: Boolean,
) = when {
  satelliteEnabled -> STYLE_URL_SATELLITE
  theme == Theme.Light -> STYLE_URL_LIGHT
  theme == Theme.Dark -> STYLE_URL_DARK
  theme == Theme.System -> if (isSystemInDarkTheme()) STYLE_URL_DARK else STYLE_URL_LIGHT
  else -> STYLE_URL_LIGHT
}
