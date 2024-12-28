package io.openbeta.features.about

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val aboutModule = module {
  viewModelOf(::AboutViewModel)
}
