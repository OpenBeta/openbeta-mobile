package io.openbeta.features.tick

import io.openbeta.navigation.Navigator
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val tickModule = module {
  viewModel<TickViewModel> { parameters ->
    TickViewModel(
      args = parameters.get<TickArgs>(),
      navigator = get<Navigator>(),
    )
  }
}
