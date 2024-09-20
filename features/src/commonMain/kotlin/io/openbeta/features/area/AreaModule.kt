package io.openbeta.features.area

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val areaModule = module {

  viewModel { parameters ->
    AreaViewModel(
      args = parameters.get(),
      areaRepository = get(),
      navigator = get(),
    )
  }
}
