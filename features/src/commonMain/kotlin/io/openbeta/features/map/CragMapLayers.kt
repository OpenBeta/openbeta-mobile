package io.openbeta.features.map

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import io.openbeta.location.DeviceLocation
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import openbeta.features.generated.resources.Res
import org.maplibre.compose.expression.dsl.asString
import org.maplibre.compose.expression.dsl.const
import org.maplibre.compose.expression.dsl.feature
import org.maplibre.compose.expression.dsl.image
import org.maplibre.compose.expression.dsl.neq
import org.maplibre.compose.expression.dsl.textOffset
import org.maplibre.compose.expression.value.SymbolAnchor
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layer.FillLayer
import org.maplibre.compose.layer.LineLayer
import org.maplibre.compose.layer.SymbolLayer
import org.maplibre.compose.location.LocationPuckLayer
import org.maplibre.compose.location.LocationPuckStyle
import org.maplibre.compose.source.GeoJsonData
import org.maplibre.compose.source.rememberGeoJsonSource
import org.maplibre.compose.source.rememberVectorTileSource
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.Geometry
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.units.extensions.meters

// The bare minimum accuracy we attempt to display is if we can determine location within 100 meters.
private const val ACCURACY_THRESHOLD_METERS = 100

private const val OUTLINE_FILL_OPACITY = 0.1f

@Composable
internal fun CragLayer(
  textColor: Color,
  haloColor: Color,
  selectedAreaId: String?,
  onFeatureClick: (Feature<Geometry?, JsonObject?>) -> Unit,
) {
  val cragVectorSource = rememberVectorTileSource(Res.getUri("files/crag-tileset.json"))

  val textSize = MaterialTheme.typography.bodyMedium.fontSize

  SymbolLayer(
    id = "crags",
    source = cragVectorSource,
    sourceLayer = "crags",
  ) {
    filter = feature["id"].asString().neq(const(selectedAreaId.orEmpty()))
    textField = feature["name"].asString()
    textAllowOverlap = const(false)
    textIgnorePlacement = const(false)
    textAnchor = const(SymbolAnchor.Top)
    textHaloWidth = const(1.dp)
    textHaloBlur = const(.25.dp)
    this.textColor = const(textColor)
    textHaloColor = const(haloColor)
    textOffset = textOffset(x = 0.em, y = .5.em)
    this.textSize = const(textSize)
    textOptional = const(true)
    iconImage = image("circle-dot")
    iconAllowOverlap = const(false)
    iconIgnorePlacement = const(false)
    iconColor = const(textColor)
    iconHaloColor = const(haloColor)
    iconHaloBlur = const(.25.dp)
    iconHaloWidth = const(1.dp)
    iconOptional = const(false)
    interactions {
      onClick { event ->
        onFeatureClick(event.hits.first().feature)

        ClickResult.Consume
      }
    }
  }
}

@Composable
internal fun SelectedAreaOutlineLayer(selection: CragMapSelection?) {
  val outline = remember(selection) {
    selection?.polygon?.toRoundedPolygon()
      ?.let { GeoJsonData.Features(it) }
      ?: emptyFeatureCollection
  }
  val outlineSource = rememberGeoJsonSource(data = outline)

  FillLayer(
    id = "selected-area-fill",
    source = outlineSource,
  ) {
    color = const(selectedAreaColor)
    opacity = const(OUTLINE_FILL_OPACITY)
  }

  LineLayer(
    id = "selected-area-outline",
    source = outlineSource,
  ) {
    color = const(selectedAreaColor)
    width = const(2.dp)
  }
}

@Composable
internal fun SelectedCragLayer(
  selection: CragMapSelection?,
  haloColor: Color,
) {
  val selectedCragSource = rememberGeoJsonSource(
    data = selection?.let { GeoJsonData.Features(it.toFeature()) }
      ?: emptyFeatureCollection,
  ) {
    minZoom = 0
    maxZoom = 24
  }

  val textSize = MaterialTheme.typography.bodyMedium.fontSize

  SymbolLayer(
    id = "selected-crag",
    source = selectedCragSource,
  ) {
    textField = feature["name"].asString()
    textAllowOverlap = const(true)
    textIgnorePlacement = const(false)
    textAnchor = const(SymbolAnchor.Top)
    textHaloWidth = const(1.dp)
    textHaloBlur = const(.25.dp)
    textFont = const(listOf("Open Sans Bold"))
    textColor = const(selectedAreaColor)
    textHaloColor = const(haloColor)
    textOffset = textOffset(x = 0.em, y = .5.em)
    this.textSize = const(textSize)
    textOptional = const(false)
    iconImage = image("circle-dot")
    iconSize = const(1.2f)
    iconAllowOverlap = const(true)
    iconIgnorePlacement = const(false)
    iconColor = const(selectedAreaColor)
    iconHaloColor = const(haloColor)
    iconHaloBlur = const(.25.dp)
    iconHaloWidth = const(1.dp)
    iconOptional = const(false)
  }
}

@Composable
internal fun LocationLayer(deviceLocation: DeviceLocation?) {
  val accuracyRadius = deviceLocation?.accuracy
    ?.takeIf { it <= ACCURACY_THRESHOLD_METERS }
    ?.meters

  LocationPuckLayer(
    id = "location-indicator",
    location = deviceLocation?.toPosition(),
    accuracyRadius = accuracyRadius,
  ) {
    style = LocationPuckStyle(
      color = locationPuckColor,
      borderColor = White,
      shadowRadius = 13.dp,
      accuracyColor = locationPuckColor.copy(alpha = 0.15f),
      accuracyBorderWidth = 1.dp,
      accuracyBorderColor = locationPuckColor,
    )
  }
}

private fun CragMapSelection.toFeature() = Feature(
  geometry = Point(location.toPosition()),
  properties = buildJsonObject {
    put(
      key = "name",
      value = area.name,
    )
  },
)
