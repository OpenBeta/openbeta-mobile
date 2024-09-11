package io.openbeta.shared

import io.openbeta.shared.di.appModule
import org.koin.core.context.startKoin

fun setUpKoin() = startKoin {
  modules(appModule)
}
