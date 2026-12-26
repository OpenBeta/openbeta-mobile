package io.openbeta.data.remote.di

import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path
import okio.Path.Companion.toPath
import org.koin.dsl.module
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
internal actual val browsedImagesDirectoryModule = module {
  single<Path>(browsedImagesPath) {
    val directory: NSURL? = NSFileManager.defaultManager.URLForDirectory(
      directory = NSCachesDirectory,
      inDomain = NSUserDomainMask,
      appropriateForURL = null,
      create = true,
      error = null,
    )?.URLByAppendingPathComponent("browsed-images")

    requireNotNull(directory?.path).toPath()
  }
}
