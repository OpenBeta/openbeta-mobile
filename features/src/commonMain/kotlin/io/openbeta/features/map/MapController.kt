package io.openbeta.features.map

import io.openbeta.data.location.Location
import io.openbeta.features.map.MapEvent.ResetBearing
import io.openbeta.util.common.log.log
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.maplibre.compose.util.DpPadding

class MapController {

  private val _mapEvents = Channel<MapEvent>(capacity = 1)
  val mapEvents = _mapEvents.receiveAsFlow()

  suspend fun resetBearing() {
    log.i { "Resetting map bearing" }

    _mapEvents.send(ResetBearing)
  }

  suspend fun centerOnLocation(
    location: Location,
    padding: DpPadding = DpPadding.Zero,
  ) {
    log.i { "Centering on location: $location with padding $padding" }

    _mapEvents.send(
      MapEvent.CenterOnLocation(
        location = location,
        padding = padding,
      ),
    )
  }
}
