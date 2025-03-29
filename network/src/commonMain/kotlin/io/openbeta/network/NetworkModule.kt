package io.openbeta.network

import com.apollographql.apollo.annotations.ApolloExperimental
import io.openbeta.util.coroutines.di.MainContext
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext
import com.apollographql.apollo.network.NetworkMonitor as ApolloNetworkMonitor

val networkModule = module {

  @OptIn(ApolloExperimental::class)
  single<NetworkMonitor>(createdAtStart = true) {
    ApolloBackedNetworkMonitor(
      apolloNetworkMonitor = get<ApolloNetworkMonitor>(),
      coroutineContext = get<CoroutineContext>(MainContext),
    )
  }
}
