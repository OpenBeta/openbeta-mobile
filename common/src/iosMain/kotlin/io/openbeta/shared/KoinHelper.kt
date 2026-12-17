package io.openbeta.shared

import io.openbeta.shared.di.appModule
import io.openbeta.util.common.version.iosVersionModule
import io.openbeta.work.BackgroundWorkTaskProvider
import org.koin.core.context.startKoin
import org.koin.dsl.module

/**
 * Starts Koin with the modules the iOS app needs.
 *
 * @param backgroundWorkTaskProvider Keeps the app running while background work runs.
 * @return the started [org.koin.core.KoinApplication].
 */
fun setUpKoin(backgroundWorkTaskProvider: BackgroundWorkTaskProvider) = startKoin {
  modules(
    appModule,
    iosVersionModule,
    module {
      single<BackgroundWorkTaskProvider> { backgroundWorkTaskProvider }
    },
  )
}
