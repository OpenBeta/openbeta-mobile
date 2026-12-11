package io.openbeta.data.location

import io.openbeta.util.common.numbers.format

private const val FORMAT_PATTERN = "####.00000"

data class Location(
  val latitude: Double,
  val longitude: Double,
) {

  val formattedLatitude = latitude.format(FORMAT_PATTERN)

  val formattedLongitude = longitude.format(FORMAT_PATTERN)

  val displayString = "$formattedLatitude, $formattedLongitude"
}
