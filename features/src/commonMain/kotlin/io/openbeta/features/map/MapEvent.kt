package io.openbeta.features.map

import io.openbeta.data.location.Location

sealed interface MapEvent {

  data object ResetBearing : MapEvent

  data class CenterOnLocation(
    val location: Location,
  ) : MapEvent

  data class SelectArea(
    val selection: CragMapSelection,
  ) : MapEvent
}
