package io.openbeta.network

import io.openbeta.network.NetworkState.CONNECTED
import io.openbeta.network.NetworkState.OFFLINE
import io.openbeta.network.NetworkState.UNKNOWN
import io.openbeta.util.common.log.log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlin.coroutines.CoroutineContext
import com.apollographql.apollo.network.NetworkMonitor as ApolloNetworkMonitor

internal class ApolloBackedNetworkMonitor(
  apolloNetworkMonitor: ApolloNetworkMonitor,
  coroutineContext: CoroutineContext,
) : NetworkMonitor {

  private val coroutineScope = CoroutineScope(coroutineContext)

  override val networkState = apolloNetworkMonitor.isOnline
    .map { isOnline -> isOnline.toNetworkState() }
    .onEach { log.d { "Network state changed: $it" } }
    .stateIn(
      scope = coroutineScope,
      started = Eagerly,
      initialValue = UNKNOWN,
    )

  private fun Boolean?.toNetworkState() = when (this) {
    true -> CONNECTED
    false -> OFFLINE
    null -> UNKNOWN
  }
}
