package io.openbeta.features.search

import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

internal val searchModule = module {

  factoryOf(::SearchScreenModel)
}
