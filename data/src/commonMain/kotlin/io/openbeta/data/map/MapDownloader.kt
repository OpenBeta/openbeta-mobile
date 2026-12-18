package io.openbeta.data.map

import io.openbeta.data.location.Location

/**
 * Downloads map tiles so that downloaded areas display without a network connection.
 */
interface MapDownloader {

  /**
   * Starts downloading the map tiles around [leafLocations] for the downloaded area [areaId].
   */
  suspend fun downloadArea(
    areaId: String,
    leafLocations: List<Location>,
  )

  /**
   * Removes the map tiles downloaded for [areaId].
   */
  suspend fun removeArea(areaId: String)
}
