package io.openbeta.network

/**
 * State of the network connection of the device.
 */
@Suppress("UndocumentedPublicProperty")
enum class NetworkState {
  CONNECTED,
  OFFLINE,
  UNKNOWN,
}
