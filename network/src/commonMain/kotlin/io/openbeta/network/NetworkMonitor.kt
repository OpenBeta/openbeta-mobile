package io.openbeta.network

import kotlinx.coroutines.flow.StateFlow

interface NetworkMonitor {

  val networkState: StateFlow<NetworkState>
}
