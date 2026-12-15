package io.openbeta.features.home

import io.openbeta.navigation.navDestination
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val homeModule = module {
  navDestination<HomeScreen> { navKey, _ -> navKey.Content() }

  viewModelOf(::HomeViewModel)
}
