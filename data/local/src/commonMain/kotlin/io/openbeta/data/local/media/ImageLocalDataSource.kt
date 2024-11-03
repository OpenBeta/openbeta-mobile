package io.openbeta.data.local.media

import io.openbeta.util.common.result.Result

interface ImageLocalDataSource {

  suspend fun getImagesWithUrls(urls: List<String>): Result<List<ImageWithTags>>

  suspend fun putImages(images: List<ImageWithTags>): Result<Unit>

  suspend fun deleteAllImages(): Result<Unit>
}
