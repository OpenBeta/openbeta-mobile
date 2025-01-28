package io.openbeta.data.local.media

import androidx.sqlite.SQLiteException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class ImageRoomDataSource(
  private val imageDao: ImageDao,
) : ImageLocalDataSource {

  override suspend fun getImagesWithUrls(urls: List<String>) = try {
    Result.success(imageDao.getImagesWithUrls(urls))
  } catch (e: SQLiteException) {
    log.e(e) { "Error reading images" }

    Result.failure(Error.DbError.ReadError)
  }

  override suspend fun putImages(images: List<ImageWithTags>) = try {
    Result.success(imageDao.putImagesWithTags(images))
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing images" }

    Result.failure(Error.DbError.WriteError)
  }

  override suspend fun deleteAllImages() = try {
    log.i { "Deleting all images" }

    Result.success(imageDao.deleteAllImagesWithTags())
  } catch (e: SQLiteException) {
    log.e(e) { "Error deleting image tags" }

    Result.failure(Error.DbError.WriteError)
  }
}
