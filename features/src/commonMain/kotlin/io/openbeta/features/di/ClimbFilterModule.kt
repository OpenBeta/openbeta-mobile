package io.openbeta.features.di

import io.openbeta.features.climbfilter.ClimbFilterSheet
import io.openbeta.features.climbfilter.ClimbFilterViewModel
import io.openbeta.navigation.navDestination
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val climbFilterModule = module {
  navDestination<ClimbFilterSheet>()

  viewModelOf(::ClimbFilterViewModel)
}
