package io.openbeta.location

/**
 * Location of the device.
 *
 * @property longitude Longitude in degrees.
 * @property latitude Latitude in degrees.
 * @property accuracy Horizontal accuracy of the location in meters.
 */
data class DeviceLocation(
  val longitude: Double,
  val latitude: Double,
  val accuracy: Double,
)
