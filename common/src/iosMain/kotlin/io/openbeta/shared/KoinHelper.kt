package io.openbeta.shared

import io.openbeta.shared.di.appModule
import io.openbeta.util.common.version.iosVersionModule
import io.openbeta.util.file.iosImageMeasurerModule
import org.koin.core.context.startKoin

fun setUpKoin() = startKoin {
  modules(
    appModule,
    iosVersionModule,
    iosImageMeasurerModule,
  )
}
