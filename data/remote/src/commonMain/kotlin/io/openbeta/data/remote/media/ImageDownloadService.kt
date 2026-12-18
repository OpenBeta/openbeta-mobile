package io.openbeta.data.remote.media

/**
 * Service for downloading images so that they are available offline.
 */
interface ImageDownloadService {

  /**
   * Downloads the images at the given [urls].
   */
  suspend fun download(urls: List<String>)

  /**
   * Removes the downloaded images at the given [urls].
   */
  suspend fun remove(urls: List<String>)
}
