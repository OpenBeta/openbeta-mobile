package io.openbeta.network

import app.cash.turbine.test
import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import com.apollographql.apollo.network.NetworkMonitor as ApolloNetworkMonitor

class ApolloBackedNetworkMonitorTest {

  private val apolloNetworkMonitor = FakeApolloNetworkMonitor()
  private val networkMonitor = ApolloBackedNetworkMonitor(
    apolloNetworkMonitor = apolloNetworkMonitor,
    coroutineContext = UnconfinedTestDispatcher(),
  )

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun networkStateFollowsApolloOnlineState() = runTest {
    networkMonitor.networkState.test {
      assertEquals(NetworkState.UNKNOWN, awaitItem())

      apolloNetworkMonitor.isOnline.value = true
      assertEquals(NetworkState.CONNECTED, awaitItem())

      apolloNetworkMonitor.isOnline.value = false
      assertEquals(NetworkState.OFFLINE, awaitItem())

      apolloNetworkMonitor.isOnline.value = null
      assertEquals(NetworkState.UNKNOWN, awaitItem())
    }
  }

  private class FakeApolloNetworkMonitor : ApolloNetworkMonitor {

    override val isOnline = MutableStateFlow<Boolean?>(null)

    override fun close() = Unit
  }
}
