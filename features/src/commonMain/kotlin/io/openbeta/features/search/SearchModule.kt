package io.openbeta.features.search

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val searchModule = module {

  viewModelOf(::SearchViewModel)
}
