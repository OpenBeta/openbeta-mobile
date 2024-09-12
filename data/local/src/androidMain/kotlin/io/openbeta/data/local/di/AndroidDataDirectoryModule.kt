package io.openbeta.data.local.di

import okio.Path
import okio.Path.Companion.toPath
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

internal actual val dataDirectoryModule = module {

  single<Path>(PreferencesPath) {
    val preferencesFileName = get<String>(PreferencesFileName)

    androidContext()
      .filesDir
      .resolve(preferencesFileName)
      .absolutePath
      .toPath()
  }

  single<Path>(DatabasePath) {
    val databaseFileName = get<String>(DatabaseFileName)

    androidContext()
      .getDatabasePath(databaseFileName)
      .absolutePath
      .toPath()
  }
}
