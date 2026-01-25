package io.openbeta.util.network.di

import io.openbeta.util.network.KermitKtorLogger
import org.koin.dsl.module

val networkUtilModule = module {

  single { KermitKtorLogger() }
}
