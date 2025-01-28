package io.openbeta.data.media

import io.openbeta.data.local.media.ImageLocalDataSource
import io.openbeta.util.common.result.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultImageRepository(
  private val imageLocalDataSource: ImageLocalDataSource,
  private val coroutineContext: CoroutineContext,
) : ImageRepository {

  override suspend fun getImagesForUrls(urls: List<String>) = withContext(coroutineContext) {
    imageLocalDataSource.getImagesWithUrls(urls)
      .map {
        it.toDomainModels()
          .sortedBy { urls.indexOf(it.url) }
      }
  }

  override suspend fun putImages(images: List<Image>) = withContext(coroutineContext) {
    imageLocalDataSource.putImages(images.toLocalModels())
  }

  override suspend fun deleteAllImages() = withContext(coroutineContext) {
    imageLocalDataSource.deleteAllImages()
  }
}
