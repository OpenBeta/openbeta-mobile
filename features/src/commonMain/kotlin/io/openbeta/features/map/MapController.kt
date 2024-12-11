package io.openbeta.features.map

import io.openbeta.features.map.MapEvent.CenterOnUserLocation
import io.openbeta.features.map.MapEvent.ResetBearing
import io.openbeta.util.common.log.log
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

internal class MapController {

  private val _mapEvents = MutableSharedFlow<MapEvent>()
  val mapEvents = _mapEvents.asSharedFlow()

  suspend fun resetBearing() {
    log.i { "Resetting map bearing" }

    _mapEvents.emit(ResetBearing)
  }

  suspend fun centerOnUserLocation() {
    log.i { "Centering on user location" }

    _mapEvents.emit(CenterOnUserLocation)
  }
}
