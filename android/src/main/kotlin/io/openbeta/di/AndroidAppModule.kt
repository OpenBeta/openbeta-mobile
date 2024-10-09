package io.openbeta.di

import android.content.pm.PackageManager
import io.openbeta.shared.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidAppModule = module {

  includes(appModule)

  single<PackageManager> {
    androidContext().packageManager
  }
}
