package io.openbeta.features.climb

import io.openbeta.data.climb.ClimbRepository
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.map.MapLauncher
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val climbModule = module {

  viewModel<ClimbViewModel> { parameters ->
    ClimbViewModel(
      args = parameters.get<ClimbScreenArgs>(),
      climbRepository = get<ClimbRepository>(),
      navigator = get<Navigator>(),
      mapLauncher = get<MapLauncher>(),
    )
  }
}
