package io.openbeta.data.remote.di

import com.apollographql.apollo.annotations.ApolloExperimental
import com.apollographql.apollo.network.NetworkMonitor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

internal actual val networkMonitorModule = module {

  @OptIn(ApolloExperimental::class)
  @Suppress("detekt:MissingUseCall")
  single<NetworkMonitor> {
    NetworkMonitor(androidContext())
  }
}
