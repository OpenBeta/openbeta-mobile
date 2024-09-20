package io.openbeta.features.climb

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val climbModule = module {

  viewModel<ClimbViewModel> { parameters ->
    ClimbViewModel(
      args = parameters.get(),
      climbRepository = get(),
      navigator = get(),
    )
  }
}
