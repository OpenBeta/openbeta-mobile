package io.openbeta.network

import io.openbeta.util.coroutines.di.MainContext
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext
import com.apollographql.apollo.network.NetworkMonitor as ApolloNetworkMonitor

val networkModule = module {

  single<NetworkMonitor>(createdAtStart = true) {
    ApolloBackedNetworkMonitor(
      apolloNetworkMonitor = get<ApolloNetworkMonitor>(),
      coroutineContext = get<CoroutineContext>(MainContext),
    )
  }
}
