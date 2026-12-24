package io.openbeta.features.testfixtures

import io.openbeta.network.NetworkMonitor
import io.openbeta.network.NetworkState
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * [NetworkMonitor] that starts out connected.
 */
class FakeNetworkMonitor : NetworkMonitor {

  override val networkState = MutableStateFlow(NetworkState.CONNECTED)
}
