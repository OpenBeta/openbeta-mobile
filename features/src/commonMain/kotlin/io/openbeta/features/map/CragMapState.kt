
package io.openbeta.features.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import io.openbeta.data.map.CragMapArea
import io.openbeta.data.map.CragMapAreaParser
import io.openbeta.location.DeviceLocation
import kotlinx.serialization.json.JsonObject
import org.koin.compose.koinInject
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.Geometry

@Composable
fun rememberCragMapState(
  satelliteEnabled: Boolean,
  deviceLocation: DeviceLocation? = null,
): CragMapState {
  val areaParser = koinInject<CragMapAreaParser>()

  val styleUrl = getMapStyleUrl(satelliteEnabled)
  val textColor = getTextColor(satelliteEnabled)
  val haloColor = getTextHaloColor(satelliteEnabled)

  val selectedFeature = remember {
    mutableStateOf<Feature<Geometry?, JsonObject?>?>(null)
  }

  val mapState = rememberMapState(
    baseStyle = BaseStyle.Uri(styleUrl),
    styleOptions = getMapStyleOptions(terrainEnabled = isTerrainEnabled(satelliteEnabled)),
    initialCameraPosition = defaultMapCameraPosition,
  ) {
    CragLayer(
      textColor = textColor,
      haloColor = haloColor,
      selectedFeature = selectedFeature.value,
      onFeatureClick = { feature ->
        selectedFeature.value = feature
      },
    )

    SelectedCragLayer(
      selectedFeature = selectedFeature.value,
      haloColor = haloColor,
    )

    LocationLayer(deviceLocation = deviceLocation)
  }

  return remember(mapState, selectedFeature, areaParser) {
    CragMapState(
      mapState = mapState,
      mutableSelectedFeature = selectedFeature,
      areaParser = areaParser,
    )
  }
}

@Stable
class CragMapState(
  val mapState: MapState,
  private val mutableSelectedFeature: MutableState<Feature<Geometry?, JsonObject?>?>,
  areaParser: CragMapAreaParser,
) {
  val selectedFeature: State<Feature<Geometry?, JsonObject?>?> =
    mutableSelectedFeature

  val selectedArea: State<CragMapArea?> = derivedStateOf {
    selectedFeature.value
      ?.properties
      ?.let(areaParser::parseCragMapArea)
  }

  fun selectFeature(feature: Feature<Geometry?, JsonObject?>?) {
    mutableSelectedFeature.value = feature
  }

  fun clearSelection() {
    selectFeature(null)
  }
}

@Suppress("ComposeCompositionLocalUsage")
val LocalCragMapState = staticCompositionLocalOf<CragMapState> {
  error("CragMapState not provided")
}
