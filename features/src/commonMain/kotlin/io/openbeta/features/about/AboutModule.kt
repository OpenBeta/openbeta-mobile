package io.openbeta.features.about

import io.openbeta.features.home.homeMenuPopTransition
import io.openbeta.features.home.homeMenuTransition
import io.openbeta.navigation.navDestination
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val aboutModule = module {
  navDestination<AboutScreen>(
    transition = homeMenuTransition,
    popTransition = homeMenuPopTransition,
  ) { navKey, _ -> navKey.Content() }

  viewModelOf(::AboutViewModel)
}
