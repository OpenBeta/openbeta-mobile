package io.openbeta.network

import com.apollographql.apollo.annotations.ApolloExperimental
import io.openbeta.util.common.log.log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlin.coroutines.CoroutineContext
import com.apollographql.apollo.network.NetworkMonitor as ApolloNetworkMonitor

@OptIn(ApolloExperimental::class)
internal class ApolloBackedNetworkMonitor(
  apolloNetworkMonitor: ApolloNetworkMonitor,
  coroutineContext: CoroutineContext,
) : NetworkMonitor {

  private val coroutineScope = CoroutineScope(coroutineContext)

  @OptIn(ApolloExperimental::class)
  override val networkState = apolloNetworkMonitor.isOnline
    .map { isOnline -> isOnline.toNetworkState() }
    .onEach { log.d { "Network state changed: $it" } }
    .stateIn(
      scope = coroutineScope,
      started = Eagerly,
      initialValue = NetworkState.UNKNOWN,
    )

  private fun Boolean?.toNetworkState() = when (this) {
    true -> NetworkState.CONNECTED
    false -> NetworkState.OFFLINE
    else -> NetworkState.UNKNOWN
  }
}
