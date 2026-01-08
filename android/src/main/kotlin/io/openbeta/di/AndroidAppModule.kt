package io.openbeta.di

import android.content.pm.PackageManager
import io.openbeta.shared.di.appModule
import io.openbeta.util.common.version.VersionProvider
import io.openbeta.util.file.androidImageMeasurerModule
import io.openbeta.version.AndroidVersionProvider
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val androidAppModule = module {

  includes(
    appModule,
    androidImageMeasurerModule,
  )

  single<PackageManager> {
    androidContext().packageManager
  }

  singleOf(::AndroidVersionProvider) bind VersionProvider::class
}
