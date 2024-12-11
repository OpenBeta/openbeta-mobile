package io.openbeta.features.map

internal sealed interface MapEvent {

  data object ResetBearing : MapEvent

  data object CenterOnUserLocation : MapEvent
}
