package io.openbeta.data.remote.di

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.annotation.ExperimentalCoilApi
import coil3.decode.BlackholeDecoder
import coil3.disk.DiskCache
import coil3.request.CachePolicy.DISABLED
import coil3.request.CachePolicy.ENABLED
import coil3.request.CachePolicy.READ_ONLY
import coil3.request.CachePolicy.WRITE_ONLY
import okio.Path
import org.koin.core.qualifier.named
import org.koin.dsl.module

// Huge disk cache to allow for downloading a lot of areas.
private const val DISK_CACHE_MAX_SIZE_BYTES = 1024L * 1024L * 1024L // 1GB

internal val imageDownloader = named("image-downloader")

@OptIn(ExperimentalCoilApi::class)
internal val imageLoaderModule = module {

  single<DiskCache> {
    DiskCache.Builder()
      .directory(get<Path>())
      .maxSizeBytes(DISK_CACHE_MAX_SIZE_BYTES)
      .build()
  }

  // Default app image loader: read downloaded-image cache, never write to it.
  single<ImageLoader> {
    ImageLoader.Builder(get<PlatformContext>())
      .memoryCachePolicy(ENABLED)
      .diskCachePolicy(READ_ONLY)
      .diskCache { get<DiskCache>() }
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
