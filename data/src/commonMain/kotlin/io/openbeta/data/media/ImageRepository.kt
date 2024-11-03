package io.openbeta.data.media

import io.openbeta.util.common.result.Result

interface ImageRepository {

  suspend fun getImagesForUrls(urls: List<String>): Result<List<Image>>

  suspend fun putImages(images: List<Image>): Result<Unit>

  suspend fun deleteAllImages(): Result<Unit>
}
