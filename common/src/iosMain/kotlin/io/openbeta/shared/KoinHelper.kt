package io.openbeta.shared

import io.openbeta.shared.di.appModule
import io.openbeta.util.common.version.iosVersionModule
import org.koin.core.context.startKoin

/**
 * Starts Koin with the modules the iOS app needs.
 *
 * @return the started [org.koin.core.KoinApplication].
 */
fun setUpKoin() = startKoin {
  modules(
    appModule,
    iosVersionModule,
  )
}
