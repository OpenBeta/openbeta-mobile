package io.openbeta.ui.common.map

import io.openbeta.data.location.Location

/**
 * Opens map application in a new task
 */
interface MapLauncher {

  /**
   * Open map application centered on [location]
   *
   * @param location Map will be centered on this location
   * @param name Name for the dropped pin on the map
   */
  fun openMap(
    location: Location,
    name: String,
  )
}
