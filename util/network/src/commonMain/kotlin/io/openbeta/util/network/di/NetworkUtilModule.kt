package io.openbeta.util.network.di

import io.openbeta.util.network.KermitKtorLogger
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val networkUtilModule = module {

  singleOf(::KermitKtorLogger)
}
