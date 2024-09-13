package io.openbeta.features.climb

import org.koin.dsl.module

internal val climbModule = module {

  factory<ClimbScreenModel> { parameters ->
    ClimbScreenModel(
      args = parameters.get(),
      climbRepository = get(),
      navigator = get(),
    )
  }
}
