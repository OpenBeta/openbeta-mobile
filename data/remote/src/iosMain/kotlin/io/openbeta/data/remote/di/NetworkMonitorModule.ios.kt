package io.openbeta.data.remote.di

import com.apollographql.apollo.annotations.ApolloExperimental
import com.apollographql.apollo.network.NetworkMonitor
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

@OptIn(ApolloExperimental::class)
internal actual val networkMonitorModule = module {

  singleOf(::NetworkMonitor)
}
