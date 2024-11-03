package io.openbeta.data.local.media

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import androidx.room.Transaction

@Dao
internal abstract class ImageDao {

  @Transaction
  @Query("SELECT * FROM images WHERE url IN (:urls)")
  abstract suspend fun getImagesWithUrls(urls: List<String>): List<ImageWithTags>

  @Insert(onConflict = REPLACE)
  abstract suspend fun putImages(images: List<Image>)

  @Query("DELETE FROM images")
  abstract suspend fun deleteAllImages()

  @Insert(onConflict = REPLACE)
  abstract suspend fun putTags(tags: List<Image.Tag>)

  @Query("DELETE FROM image_tags")
  abstract suspend fun deleteAllTags()

  @Transaction
  open suspend fun putImagesWithTags(imagesWithTags: List<ImageWithTags>) {
    putImages(imagesWithTags.map { it.image })
    putTags(imagesWithTags.flatMap { it.tags })
  }

  @Transaction
  open suspend fun deleteAllImagesWithTags() {
    deleteAllImages()
    deleteAllTags()
  }
}
