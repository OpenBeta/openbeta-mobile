package io.openbeta.data.remote.di

import coil3.PlatformContext
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

internal actual val platformContextModule = module {
  single<PlatformContext> {
    androidApplication()
  }
}
