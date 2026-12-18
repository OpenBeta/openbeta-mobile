package io.openbeta.data.remote.media

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.request.ImageRequest
import io.openbeta.util.common.log.ImageRequestLogger
import io.openbeta.util.common.log.log

internal class CoilImageDownloadService(
  private val imageLoader: ImageLoader,
  private val platformContext: PlatformContext,
) : ImageDownloadService {

  override suspend fun download(urls: List<String>) {
    urls.distinct().forEach { url ->

      if (isImageCached(url)) {
        log.d { "Skipping download of cached image $url" }
        return@forEach
      }

      val downloadRequest = ImageRequest.Builder(platformContext)
        .data(url)
        .listener(ImageRequestLogger(url))
        .build()

      imageLoader.execute(downloadRequest)
    }
  }

  override suspend fun remove(urls: List<String>) {
    urls.forEach { url -> imageLoader.diskCache?.remove(url) }
  }

  private fun isImageCached(url: String) = imageLoader.diskCache
    ?.openSnapshot(url)
    ?.use { true }
    ?: false
}
