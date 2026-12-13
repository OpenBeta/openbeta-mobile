package io.openbeta.data.location

import io.openbeta.util.common.numbers.format

private const val FORMAT_PATTERN = "####.00000"

/**
 * Geographic coordinates.
 *
 * @property latitude Latitude in degrees.
 * @property longitude Longitude in degrees.
 */
data class Location(
  val latitude: Double,
  val longitude: Double,
) {

  /**
   * [latitude] formatted to five decimal places.
   */
  val formattedLatitude = latitude.format(FORMAT_PATTERN)

  /**
   * [longitude] formatted to five decimal places.
   */
  val formattedLongitude = longitude.format(FORMAT_PATTERN)

  /**
   * Latitude and longitude formatted for display.
   */
  val displayString = "$formattedLatitude, $formattedLongitude"
}
