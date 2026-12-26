package io.openbeta.data.remote.di

import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path
import okio.Path.Companion.toPath
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
internal actual val imageDiskCacheDirectoryModule = module {
  single<Path> {
    val fileManager = NSFileManager.defaultManager
    val directory: NSURL = requireNotNull(
      fileManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
      )?.URLByAppendingPathComponent("downloaded-images"),
    )

    // Only existing directories can be excluded from backups
    fileManager.createDirectoryAtURL(
      url = directory,
      withIntermediateDirectories = true,
      attributes = null,
      error = null,
    )
    directory.setResourceValue(
      value = true,
      forKey = NSURLIsExcludedFromBackupKey,
      error = null,
    )

    requireNotNull(directory.path).toPath()
  }
}
