package io.openbeta.data.remote.di

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.annotation.ExperimentalCoilApi
import coil3.decode.BlackholeDecoder
import coil3.disk.DiskCache
import coil3.request.CachePolicy.DISABLED
import coil3.request.CachePolicy.ENABLED
import coil3.request.CachePolicy.WRITE_ONLY
import io.openbeta.data.remote.cache.LayeredDiskCache
import okio.Path
import org.koin.core.qualifier.named
import org.koin.dsl.module

// Huge disk cache to allow for downloading a lot of areas.
private const val DISK_CACHE_MAX_SIZE_BYTES = 1024L * 1024L * 1024L // 1GB

internal val imageDownloader = named("image-downloader")
private val browsingDiskCache = named("browsing-disk-cache")

@OptIn(ExperimentalCoilApi::class)
internal val imageLoaderModule = module {

  single<DiskCache> {
    DiskCache.Builder()
      .directory(get<Path>())
      .maxSizeBytes(DISK_CACHE_MAX_SIZE_BYTES)
      .build()
  }

  single<DiskCache>(browsingDiskCache) {
    DiskCache.Builder()
      .directory(get<Path>(browsedImagesPath))
      .build()
  }

  // Default app image loader: read both caches, but only write to the browsing cache.
  single<ImageLoader> {
    ImageLoader.Builder(get<PlatformContext>())
      .memoryCachePolicy(ENABLED)
      .diskCachePolicy(ENABLED)
      .diskCache {
        LayeredDiskCache(
          readOnly = get<DiskCache>(),
          writable = get<DiskCache>(browsingDiskCache),
        )
      }
      .build()
  }

  // Download loader: write into downloaded-image cache, never read from it.
  factory<ImageLoader>(imageDownloader) {
    ImageLoader.Builder(get<PlatformContext>())
      .memoryCachePolicy(DISABLED)
      .diskCachePolicy(WRITE_ONLY)
      .diskCache { get<DiskCache>() }
      .components { add(BlackholeDecoder.Factory()) }
      .build()
  }
}
