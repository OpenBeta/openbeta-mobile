package io.openbeta.network

import kotlinx.coroutines.flow.StateFlow

/**
 * Monitors the network connection of the device.
 */
interface NetworkMonitor {

  /**
   * Current state of the network connection.
   */
  val networkState: StateFlow<NetworkState>
}
