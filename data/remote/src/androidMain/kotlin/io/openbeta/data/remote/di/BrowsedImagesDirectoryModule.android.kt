package io.openbeta.data.remote.di

import okio.Path
import okio.Path.Companion.toPath
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

internal actual val browsedImagesDirectoryModule = module {
  single<Path>(browsedImagesPath) {
    androidContext()
      .cacheDir
      .resolve("browsed-images")
      .absolutePath
      .toPath()
  }
}
