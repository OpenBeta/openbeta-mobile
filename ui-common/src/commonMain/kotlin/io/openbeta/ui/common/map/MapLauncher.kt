package io.openbeta.ui.common.map

import io.openbeta.data.location.Location
import io.openbeta.util.common.result.Result

/**
 * Opens external map application.
 */
interface MapLauncher {

  /**
   * Open external map application centered on [location].
   *
   * @param location Map will be centered on this location.
   * @param name Name for the dropped pin on the map.
   * @return [Result] indicating if the map was opened successfully.
   */
  fun openMap(
    location: Location,
    name: String,
  ): Result<Unit>
}
