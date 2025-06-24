package io.openbeta.features.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import dev.sargunv.maplibrecompose.compose.CameraState
import dev.sargunv.maplibrecompose.compose.ClickResult
import dev.sargunv.maplibrecompose.compose.MaplibreMap
import dev.sargunv.maplibrecompose.compose.layer.CircleLayer
import dev.sargunv.maplibrecompose.compose.layer.SymbolLayer
import dev.sargunv.maplibrecompose.compose.source.rememberGeoJsonSource
import dev.sargunv.maplibrecompose.compose.source.rememberVectorSource
import dev.sargunv.maplibrecompose.core.MapOptions
import dev.sargunv.maplibrecompose.core.OrnamentOptions.Companion.AllDisabled
import dev.sargunv.maplibrecompose.core.source.GeoJsonData.Features
import dev.sargunv.maplibrecompose.core.source.GeoJsonOptions
import dev.sargunv.maplibrecompose.core.source.Source
import dev.sargunv.maplibrecompose.expressions.dsl.asString
import dev.sargunv.maplibrecompose.expressions.dsl.const
import dev.sargunv.maplibrecompose.expressions.dsl.feature
import dev.sargunv.maplibrecompose.expressions.dsl.image
import dev.sargunv.maplibrecompose.expressions.dsl.neq
import dev.sargunv.maplibrecompose.expressions.dsl.offset
import dev.sargunv.maplibrecompose.expressions.value.SymbolAnchor
import dev.sargunv.maplibrecompose.material3.controls.DisappearingScaleBar
import io.github.dellisd.spatialk.geojson.Feature
import io.github.dellisd.spatialk.geojson.FeatureCollection
import io.github.dellisd.spatialk.geojson.Point
import io.github.dellisd.spatialk.geojson.Position
import io.openbeta.data.settings.Theme
import io.openbeta.features.BuildKonfig
import io.openbeta.features.map.MapController
import io.openbeta.features.map.MapEvent
import io.openbeta.features.map.MapEvent.ResetBearing
import io.openbeta.features.map.locationPuckColor
import io.openbeta.features.map.locationPuckDisabledColor
import io.openbeta.features.map.locationPuckShadowColor
import io.openbeta.features.map.moveToLocation
import io.openbeta.features.map.moveToPosition
import io.openbeta.features.map.position
import io.openbeta.features.map.resetBearing
import io.openbeta.features.map.selectedAreaColor
import io.openbeta.location.DeviceLocation
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import openbeta.features.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.koin.compose.koinInject
import kotlin.time.Duration.Companion.seconds

private val STYLE_URL_LIGHT = "https://api.maptiler.com/maps/3997c0df-f765-45fa-ae47-f3988aca8cd0/style.json" +
    "?key=${BuildKonfig.MAP_TILER_KEY}"
private val STYLE_URL_DARK = "https://api.maptiler.com/maps/c3a43774-ad98-490c-9668-2f93edc39a53/style.json" +
    "?key=${BuildKonfig.MAP_TILER_KEY}"
private val STYLE_URL_SATELLITE = "https://api.maptiler.com/maps/38310582-6b9c-499e-950d-87ec78e4d7b6/style.json" +
    "?key=${BuildKonfig.MAP_TILER_KEY}"

private const val CRAGS_SOURCE_ID = "crags-source"
private const val CRAG_LAYER_ID = "crags"
private const val SELECTED_CRAG_LAYER_ID = "selected-crag"
private const val SELECTED_CRAG_SOURCE_ID = "selected-crag"

// The bare minimum accuracy we attempt to display is if we can determine location within 100 meters.
private const val ACCURACY_THRESHOLD = 100

@Suppress("detekt:UnusedParameter")
@OptIn(ExperimentalResourceApi::class)
@Composable
internal fun CragMap(
  modifier: Modifier,
  cameraState: CameraState,
  theme: Theme,
  satelliteEnabled: Boolean,
  displayCurrentLocation: Boolean,
  deviceLocation: DeviceLocation? = null,
  onAreaClick: (JsonObject) -> Unit,
) = BoxWithConstraints(modifier = modifier) {
  // Maps are not supported in previews, so render nothing instead.
  if (LocalInspectionMode.current) return@BoxWithConstraints

  // Offset for centering the camera on a feature to account for the bottom sheet
  val cameraOffset = with(LocalDensity.current) { (constraints.maxHeight * .4f).toDp() }
  val mapController = koinInject<MapController>()
  val coroutineScope = rememberCoroutineScope()

  LaunchedEffect(Unit) {
    mapController.mapEvents.collect { event ->
      when (event) {
        ResetBearing -> cameraState.resetBearing()
        is MapEvent.CenterOnLocation -> cameraState.moveToLocation(event.location)
      }
    }
  }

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
  MaplibreMap(
    modifier = Modifier.fillMaxSize(),
    styleUri = styleUrl,
    zoomRange = 3.0f..20.0f,
    cameraState = cameraState,
    options = MapOptions(
      ornamentOptions = AllDisabled,
    ),
  ) {
    var selectedFeature: Feature? by remember { mutableStateOf(null) }

    val cragVectorSource = rememberVectorSource(
      id = CRAGS_SOURCE_ID,
      uri = Res.getUri("files/crag-tileset.json"),
    )

    SymbolLayer(
      id = CRAG_LAYER_ID,
      source = cragVectorSource,
      sourceLayer = CRAG_LAYER_ID,
      filter = feature.get("id").asString().neq(const(selectedFeature?.id ?: "")),
      textField = feature.get("name").asString(),
      textAllowOverlap = const(false),
      textIgnorePlacement = const(false),
      textAnchor = const(SymbolAnchor.Top),
      textHaloWidth = const(1.dp),
      textHaloBlur = const(.25.dp),
      textColor = const(textColor),
      textHaloColor = const(haloColor),
      textOffset = offset(0.em, .5.em),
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
        val feature = features.first()
        val areaJson = JsonObject(feature.properties)
        selectedFeature = feature

        coroutineScope.launch {
          cameraState.moveToPosition(
            position = feature.position,
            padding = PaddingValues(bottom = cameraOffset),
          )
        }

        onAreaClick(areaJson)
        ClickResult.Consume
      },
    )

    val selectedCragSource = rememberGeoJsonSource(
      id = SELECTED_CRAG_SOURCE_ID,
      data = Features(geoJson = selectedFeature ?: FeatureCollection()),
      options = GeoJsonOptions(
        minZoom = 0,
        maxZoom = 24,
      ),
    )

    SymbolLayer(
      id = SELECTED_CRAG_LAYER_ID,
      source = selectedCragSource,
      textField = feature.get("name").asString(),
      textAllowOverlap = const(true),
      textIgnorePlacement = const(false),
      textAnchor = const(SymbolAnchor.Top),
      textHaloWidth = const(1.dp),
      textHaloBlur = const(.25.dp),
      textFont = const(listOf("Open Sans Bold")),
      textColor = const(selectedAreaColor),
      textHaloColor = const(haloColor),
      textOffset = offset(0.em, .5.em),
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
      val locationSource = rememberGeoJsonSource(
        id = "location",
        data = Features(
          geoJson = Point(
            coordinates = Position(
              latitude = deviceLocation.latitude,
              longitude = deviceLocation.longitude,
            ),
          ),
        ),
      )
      LocationPuck(
        locationSource = locationSource,
        accuracy = deviceLocation.accuracy,
        metersPerDp = cameraState.metersPerDpAtTarget,
      )
    }
  }

  DisappearingScaleBar(
    modifier = Modifier.align(Alignment.BottomStart)
      .navigationBarsPadding()
      .padding(16.dp),
    color = textColor,
    haloColor = haloColor,
    metersPerDp = cameraState.metersPerDpAtTarget,
    visibilityDuration = 10.seconds,
    zoom = cameraState.position.zoom,
  )
}

@Composable
private fun LocationPuck(
  locationSource: Source,
  accuracy: Double,
  metersPerDp: Double,
) {
  val isLocationAccurate = accuracy <= ACCURACY_THRESHOLD
  CircleLayer(
    id = "location-accuracy",
    visible = isLocationAccurate,
    source = locationSource,
    radius = const((accuracy / metersPerDp).dp),
    opacity = const(.5f),
    color = const(locationPuckColor),
    strokeColor = const(locationPuckColor),
    strokeWidth = const(1.dp),
  )

  CircleLayer(
    id = "location-puck-shadow",
    source = locationSource,
    radius = const(12.dp),
    blur = const(.5f),
    color = const(locationPuckShadowColor),
  )
  CircleLayer(
    id = "location-puck",
    source = locationSource,
    radius = const(5.dp),
    strokeWidth = const(3.dp),
    strokeColor = const(Color.White),
    color = const(if (isLocationAccurate) locationPuckColor else locationPuckDisabledColor),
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
