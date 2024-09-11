package io.openbeta.features.di

import io.openbeta.features.search.searchModule
import org.koin.dsl.module

val featuresModule = module {

  includes(searchModule)
}
