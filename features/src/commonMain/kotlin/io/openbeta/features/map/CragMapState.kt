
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
  areaOutlineEnabled: Boolean,
  deviceLocation: DeviceLocation? = null,
): CragMapState {
  val areaParser = koinInject<CragMapAreaParser>()

  val styleUrl = getMapStyleUrl(satelliteEnabled)
  val textColor = getTextColor(satelliteEnabled)
  val haloColor = getTextHaloColor(satelliteEnabled)

  val selection = remember {
    mutableStateOf<CragMapSelection?>(null)
  }

  val mapState = rememberMapState(
    baseStyle = BaseStyle.Uri(styleUrl),
    styleOptions = getMapStyleOptions(satelliteEnabled),
    initialCameraPosition = defaultMapCameraPosition,
  ) {
    SelectedAreaOutlineLayer(selection = selection.value.takeIf { areaOutlineEnabled })

    CragLayer(
      textColor = textColor,
      haloColor = haloColor,
      selectedAreaId = selection.value?.area?.id,
      onFeatureClick = { feature ->
        selection.value = feature.toCragMapSelection(areaParser)
      },
    )

    SelectedCragLayer(
      selection = selection.value,
      haloColor = haloColor,
    )

    LocationLayer(deviceLocation = deviceLocation)
  }

  return remember(mapState, selection) {
    CragMapState(
      mapState = mapState,
      mutableSelection = selection,
    )
  }
}

@Stable
class CragMapState(
  val mapState: MapState,
  private val mutableSelection: MutableState<CragMapSelection?>,
) {
  val selection: State<CragMapSelection?> = mutableSelection

  val selectedArea: State<CragMapArea?> = derivedStateOf {
    mutableSelection.value?.area
  }

  fun select(selection: CragMapSelection) {
    mutableSelection.value = selection
  }

  fun clearSelection() {
    mutableSelection.value = null
  }
}

private fun Feature<Geometry?, JsonObject?>.toCragMapSelection(areaParser: CragMapAreaParser) =
  properties?.let { properties ->
    CragMapSelection(
      area = areaParser.parseCragMapArea(properties),
      location = location,
      polygon = emptyList(),
    )
  }

@Suppress("ComposeCompositionLocalUsage")
val LocalCragMapState = staticCompositionLocalOf<CragMapState> {
  error("CragMapState not provided")
}
