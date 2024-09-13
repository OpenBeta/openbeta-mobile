package io.openbeta.features.area

import org.koin.dsl.module

internal val areaModule = module {

  factory { parameters ->
    AreaScreenModel(
      args = parameters.get(),
      areaRepository = get(),
      navigator = get(),
    )
  }
}
