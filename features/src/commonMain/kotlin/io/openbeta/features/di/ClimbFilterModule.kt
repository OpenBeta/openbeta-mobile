package io.openbeta.features.di

import io.openbeta.features.climbfilter.ClimbFilterSheet
import io.openbeta.features.climbfilter.ClimbFilterViewModel
import io.openbeta.navigation.BottomSheetSceneStrategy
import io.openbeta.navigation.navDestination
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val climbFilterModule = module {
  navDestination<ClimbFilterSheet>(metadata = BottomSheetSceneStrategy.bottomSheet()) { navKey, _ -> navKey.Content() }

  viewModelOf(::ClimbFilterViewModel)
}
