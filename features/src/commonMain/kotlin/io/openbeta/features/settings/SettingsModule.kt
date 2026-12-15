package io.openbeta.features.settings

import io.openbeta.features.home.homeMenuPopTransition
import io.openbeta.features.home.homeMenuTransition
import io.openbeta.navigation.navDestination
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val settingsModule = module {
  navDestination<SettingsScreen>(
    transition = homeMenuTransition,
    popTransition = homeMenuPopTransition,
  ) { navKey, _ -> navKey.Content() }

  viewModelOf(::SettingsViewModel)
}
