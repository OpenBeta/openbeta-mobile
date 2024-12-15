package io.openbeta.features.di

import io.openbeta.features.climbfilter.ClimbFilterViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val climbFilterModule = module {

  viewModelOf(::ClimbFilterViewModel)
}
