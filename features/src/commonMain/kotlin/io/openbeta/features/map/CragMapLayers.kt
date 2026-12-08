package io.openbeta.features.map

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import io.openbeta.location.DeviceLocation
import kotlinx.serialization.json.JsonObject
import openbeta.features.generated.resources.Res
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.expressions.dsl.neq
import org.maplibre.compose.expressions.dsl.textOffset
import org.maplibre.compose.expressions.value.SymbolAnchor
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.LocationIndicatorDefaults.topImage
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.material3.LocationIndicatorLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.sources.rememberVectorTileSource
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.Geometry
import org.maplibre.spatialk.units.extensions.meters

// The bare minimum accuracy we attempt to display is if we can determine location within 100 meters.
private const val ACCURACY_THRESHOLD_METERS = 100

@Composable
internal fun CragLayer(
  textColor: Color,
  haloColor: Color,
  selectedFeature: Feature<Geometry?, JsonObject?>?,
  onFeatureClick: (Feature<Geometry?, JsonObject?>) -> Unit,
) {
  val cragVectorSource = rememberVectorTileSource(Res.getUri("files/crag-tileset.json"))

  SymbolLayer(
    id = "crags",
    source = cragVectorSource,
    sourceLayer = "crags",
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
      features.firstOrNull()
        ?.let { feature ->
          onFeatureClick(feature)

          ClickResult.Consume
        }
        ?: ClickResult.Pass
    },
  )
}

@Composable
internal fun SelectedCragLayer(
  selectedFeature: Feature<Geometry?, JsonObject?>?,
  haloColor: Color,
) {
  val selectedCragSource = rememberGeoJsonSource(
    data = selectedFeature?.let(GeoJsonData::Features)
      ?: emptyFeatureCollection,
  ) {
    minZoom = 0
    maxZoom = 24
  }

  SymbolLayer(
    id = "selected-crag",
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
}

@Composable
internal fun LocationLayer(deviceLocation: DeviceLocation?) {
  val accuracyRadius = deviceLocation?.accuracy
    ?.takeIf { it <= ACCURACY_THRESHOLD_METERS }
    ?.meters

  LocationIndicatorLayer(
    id = "location-indicator",
    location = deviceLocation?.toPosition(),
    visible = deviceLocation != null,
    accuracyRadius = accuracyRadius,
    accuracyRadiusColor = locationPuckColor.copy(alpha = 0.15f),
    accuracyRadiusBorderColor = locationPuckColor,
    topImage = topImage(
      color = locationPuckColor,
      borderColor = White,
    ),
  )
}
