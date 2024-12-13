package io.openbeta.features.map

import io.openbeta.data.location.Location

internal sealed interface MapEvent {

  data object ResetBearing : MapEvent

  data object CenterOnUserLocation : MapEvent

  data class CenterOnLocation(val location: Location) : MapEvent
}
