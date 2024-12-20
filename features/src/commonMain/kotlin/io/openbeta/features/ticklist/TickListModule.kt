package io.openbeta.features.ticklist

import io.openbeta.data.tick.TickRepository
import io.openbeta.navigation.Navigator
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val tickListModule = module {

  viewModel<TickListViewModel> { parameters ->
    TickListViewModel(
      climbId = parameters.get<String>(),
      tickRepository = get<TickRepository>(),
      navigator = get<Navigator>(),
    )
  }
}
