package io.openbeta.data.local.di

import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path
import okio.Path.Companion.toPath
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
internal actual val dataDirectoryModule = module {

  single<Path>(PreferencesPath) {
    val preferencesFileName = get<String>(PreferencesFileName)
    val documentDirectory: NSURL? = NSFileManager.defaultManager.URLForDirectory(
      directory = NSDocumentDirectory,
      inDomain = NSUserDomainMask,
      appropriateForURL = null,
      create = false,
      error = null,
    )?.URLByAppendingPathComponent(preferencesFileName)

    requireNotNull(documentDirectory?.path).toPath()
  }

  single<Path>(DatabasePath) {
    val databaseFileName = get<String>(DatabaseFileName)
    val documentDirectory: NSURL? = NSFileManager.defaultManager.URLForDirectory(
      directory = NSDocumentDirectory,
      inDomain = NSUserDomainMask,
      appropriateForURL = null,
      create = false,
      error = null,
    )?.URLByAppendingPathComponent(databaseFileName)

    requireNotNull(documentDirectory?.path).toPath()
  }
}
