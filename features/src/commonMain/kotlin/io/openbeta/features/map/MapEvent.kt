package io.openbeta.features.map

import io.openbeta.data.location.Location
import org.maplibre.compose.util.DpPadding

sealed interface MapEvent {

  data object ResetBearing : MapEvent

  data class CenterOnLocation(
    val location: Location,
    val padding: DpPadding,
  ) : MapEvent
}
