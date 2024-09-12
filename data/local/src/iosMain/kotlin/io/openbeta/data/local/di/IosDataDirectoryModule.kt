package io.openbeta.data.local.di

import okio.Path
import org.koin.dsl.module

internal actual val dataDirectoryModule = module {

  single<Path>(PreferencesPath) {
    val preferencesFileName = get<String>(PreferencesFileName)
    val documentDirectory: NSURL? = NSFileManager.defaultManager.URLForDirectory(
      directory = NSDocumentDirectory,
      inDomain = NSUserDomainMask,
      appropriateForURL = null,
      create = false,
      error = null,
    )

    requireNotNull(documentDirectory).path + "/$preferencesFileName"
  }

  single<Path>(DatabasePath) {
    val databaseFileName = get<String>(DatabaseFileName)
    val documentDirectory: NSURL? = NSFileManager.defaultManager.URLForDirectory(
      directory = NSDocumentDirectory,
      inDomain = NSUserDomainMask,
      appropriateForURL = null,
      create = false,
      error = null,
    )

    requireNotNull(documentDirectory).path + "/$databaseFileName"
  }
}
