package io.openbeta.data.remote.media

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.request.ImageRequest
import io.openbeta.util.common.log.ImageRequestLogger
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

private const val MAX_PARALLEL_DOWNLOADS = 5

internal class CoilImageDownloadService(
  private val imageLoader: ImageLoader,
  private val platformContext: PlatformContext,
  private val coroutineContext: CoroutineContext,
) : ImageDownloadService {

  // Shared between calls so that the limit holds when multiple areas are downloading at once.
  private val downloadSemaphore = Semaphore(MAX_PARALLEL_DOWNLOADS)

  override suspend fun download(urls: List<String>) = withContext(coroutineContext) {
    urls.distinct().forEach { url ->
      launch {
        downloadSemaphore.withPermit { downloadImage(url) }
      }
    }
  }

  override suspend fun remove(urls: List<String>) = withContext(coroutineContext) {
    urls.forEach { url -> imageLoader.diskCache?.remove(url) }
  }

  private suspend fun downloadImage(url: String) {
    if (isImageCached(url)) {
      log.d { "Skipping download of cached image $url" }
      return
    }

    val downloadRequest = ImageRequest.Builder(platformContext)
      .data(url)
      .listener(ImageRequestLogger(url))
      .build()

    imageLoader.execute(downloadRequest)
  }

  private fun isImageCached(url: String) = imageLoader.diskCache
    ?.openSnapshot(url)
    ?.use { true }
    ?: false
}
