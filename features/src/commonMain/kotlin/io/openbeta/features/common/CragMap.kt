
package io.openbeta.features.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import io.openbeta.data.settings.Theme
import io.openbeta.features.BuildKonfig
import io.openbeta.features.map.MapController
import io.openbeta.features.map.MapEvent
import io.openbeta.features.map.MapEvent.ResetBearing
import io.openbeta.features.map.defaultMapCameraPosition
import io.openbeta.features.map.emptyFeatureCollection
import io.openbeta.features.map.locationPuckColor
import io.openbeta.features.map.moveToLocation
import io.openbeta.features.map.position
import io.openbeta.features.map.resetBearing
import io.openbeta.features.map.selectedAreaColor
import io.openbeta.location.DeviceLocation
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import openbeta.features.generated.resources.Res
import org.koin.compose.koinInject
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.expressions.dsl.meters
import org.maplibre.compose.expressions.dsl.neq
import org.maplibre.compose.expressions.dsl.textOffset
import org.maplibre.compose.expressions.value.SymbolAnchor
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.LocationIndicatorDefaults.topImage
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.CameraConstraints
import org.maplibre.compose.map.LocalMapState
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.material3.DisappearingScaleBar
import org.maplibre.compose.material3.LocationIndicatorLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.sources.rememberVectorTileSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.DpPadding
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.Geometry
import org.maplibre.spatialk.geojson.Position
import org.maplibre.spatialk.units.extensions.meters
import kotlin.time.Duration.Companion.seconds

private val STYLE_URL_LIGHT =
  "https://api.maptiler.com/maps/3997c0df-f765-45fa-ae47-f3988aca8cd0/style.json?key=${BuildKonfig.MAP_TILER_KEY}"
private val STYLE_URL_DARK =
  "https://api.maptiler.com/maps/c3a43774-ad98-490c-9668-2f93edc39a53/style.json?key=${BuildKonfig.MAP_TILER_KEY}"
private val STYLE_URL_SATELLITE =
  "https://api.maptiler.com/maps/38310582-6b9c-499e-950d-87ec78e4d7b6/style.json?key=${BuildKonfig.MAP_TILER_KEY}"

private const val CRAG_LAYER_ID = "crags"
private const val SELECTED_CRAG_LAYER_ID = "selected-crag"

// The bare minimum accuracy we attempt to display is if we can determine location within 100 meters.
private const val ACCURACY_THRESHOLD = 100

@Composable
internal fun CragMap(
  modifier: Modifier,
  theme: Theme,
  satelliteEnabled: Boolean,
  displayCurrentLocation: Boolean,
  deviceLocation: DeviceLocation? = null,
  onMapStateCreated: (MapState) -> Unit = {},
  onAreaClick: (JsonObject) -> Unit,
) = BoxWithConstraints(modifier = modifier) {
  // Maps are not supported in previews, so render nothing instead.
  if (LocalInspectionMode.current) return@BoxWithConstraints

  // Offset for centering the camera on a feature to account for the bottom sheet.
  val cameraOffset = with(LocalDensity.current) {
    (constraints.maxHeight * .4f).toDp()
  }

  val mapController = koinInject<MapController>()
  val coroutineScope = rememberCoroutineScope()

  val styleUrl = getMapStyleUrl(
    theme = theme,
    satelliteEnabled = satelliteEnabled,
  )
  val textColor = getTextColor(
    theme = theme,
    satelliteEnabled = satelliteEnabled,
  )
  val haloColor = getTextHaloColor(
    theme = theme,
    satelliteEnabled = satelliteEnabled,
  )
  val mapState = rememberMapState(
    baseStyle = BaseStyle.Uri(styleUrl),
    initialCameraPosition = defaultMapCameraPosition,
  ) {
    var selectedFeature: Feature<Geometry?, JsonObject?>? by remember {
      mutableStateOf(null)
    }

    val cragVectorSource = rememberVectorTileSource(Res.getUri("files/crag-tileset.json"))
    val localMapState = checkNotNull(LocalMapState.current)

    SymbolLayer(
      id = CRAG_LAYER_ID,
      source = cragVectorSource,
      sourceLayer = CRAG_LAYER_ID,
      filter = feature["id"].asString().neq(const(selectedFeature?.id?.toString().orEmpty())),
      textField = feature["name"].asString(),
      textAllowOverlap = const(false),
      textIgnorePlacement = const(false),
      textAnchor = const(SymbolAnchor.Top),
      textHaloWidth = const(1.dp),
      textHaloBlur = const(.25.dp),
      textColor = const(textColor),
      textHaloColor = const(haloColor),
      textOffset = textOffset(x = 0.em, y = .5.em),
      textSize = const(MaterialTheme.typography.bodyMedium.fontSize),
      textOptional = const(true),
      iconImage = image("circle-dot"),
      iconAllowOverlap = const(false),
      iconIgnorePlacement = const(false),
      iconColor = const(textColor),
      iconHaloColor = const(haloColor),
      iconHaloBlur = const(.25.dp),
      iconHaloWidth = const(1.dp),
      iconOptional = const(false),
      onClick = { features ->
        val feature = features.firstOrNull()

        if (feature == null) {
          ClickResult.Pass
        } else {
          val areaJson = JsonObject(feature.properties.orEmpty())
          selectedFeature = feature

          coroutineScope.launch {
            localMapState.animateCamera(
              update = CameraUpdate(
                center = feature.position,
                padding = DpPadding(bottom = cameraOffset),
              ),
            )
          }

          onAreaClick(areaJson)
          ClickResult.Consume
        }
      },
    )

    val selectedCragSource = rememberGeoJsonSource(
      data = selectedFeature?.let(GeoJsonData::Features)
        ?: emptyFeatureCollection,
    ) {
      minZoom = 0
      maxZoom = 24
    }

    SymbolLayer(
      id = SELECTED_CRAG_LAYER_ID,
      source = selectedCragSource,
      textField = feature["name"].asString(),
      textAllowOverlap = const(true),
      textIgnorePlacement = const(false),
      textAnchor = const(SymbolAnchor.Top),
      textHaloWidth = const(1.dp),
      textHaloBlur = const(.25.dp),
      textFont = const(listOf("Open Sans Bold")),
      textColor = const(selectedAreaColor),
      textHaloColor = const(haloColor),
      textOffset = textOffset(x = 0.em, y = .5.em),
      textSize = const(MaterialTheme.typography.bodyMedium.fontSize),
      textOptional = const(false),
      iconImage = image("circle-dot"),
      iconSize = const(1.2f),
      iconAllowOverlap = const(true),
      iconIgnorePlacement = const(false),
      iconColor = const(selectedAreaColor),
      iconHaloColor = const(haloColor),
      iconHaloBlur = const(.25.dp),
      iconHaloWidth = const(1.dp),
      iconOptional = const(false),
    )

    if (displayCurrentLocation && deviceLocation != null) {
      LocationIndicatorLayer(
        id = "location-indicator",
        location = Position(
          latitude = deviceLocation.latitude,
          longitude = deviceLocation.longitude,
        ),
        accuracyRadius = deviceLocation.accuracy.takeIf { it <= ACCURACY_THRESHOLD }?.meters,
        accuracyRadiusColor = locationPuckColor.copy(alpha = 0.15f),
        accuracyRadiusBorderColor = locationPuckColor,
        topImage = topImage(
          color = locationPuckColor,
          borderColor = White,
        ),
      )
    }
  }

  LaunchedEffect(mapState) {
    onMapStateCreated(mapState)
  }

  LaunchedEffect(Unit) {
    mapController.mapEvents.collect { event ->
      when (event) {
        ResetBearing -> mapState.resetBearing()
        is MapEvent.CenterOnLocation -> mapState.moveToLocation(event.location)
      }
    }
  }

  MaplibreMap(
    modifier = Modifier.fillMaxSize(),
    state = mapState,
    cameraConstraints = CameraConstraints {
      minZoom = 3.0
      maxZoom = 20.0
    },
    overlay = {},
  )

  DisappearingScaleBar(
    modifier = Modifier.align(Alignment.BottomStart)
      .navigationBarsPadding()
      .padding(16.dp),
    color = textColor,
    haloColor = haloColor,
    metersPerDp = { mapState.viewport?.metersPerDpAtCenter ?: 0.0 },
    zoom = { mapState.cameraPosition.zoom },
    visibilityDuration = 10.seconds,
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
  isDarkMode(theme) -> MaterialTheme.colorScheme.onBackground
  else -> MaterialTheme.colorScheme.background
}

@Composable
private fun getTextHaloColor(
  theme: Theme,
  satelliteEnabled: Boolean,
) = when {
  !satelliteEnabled -> MaterialTheme.colorScheme.background
  isDarkMode(theme) -> MaterialTheme.colorScheme.background
  else -> MaterialTheme.colorScheme.onBackground
}

@Composable
private fun isDarkMode(theme: Theme) = theme == Theme.Dark || (theme == Theme.System && isSystemInDarkTheme())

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
