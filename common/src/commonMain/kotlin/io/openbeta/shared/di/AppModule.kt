package io.openbeta.shared.di

import io.openbeta.navigation.navigationModule
import org.koin.dsl.module

internal val appModule = module {

  includes(navigationModule)
}
