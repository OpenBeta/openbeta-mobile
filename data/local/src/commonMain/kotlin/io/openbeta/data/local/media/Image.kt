package io.openbeta.data.local.media

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "images")
class Image(
  @PrimaryKey
  val url: String,
  val username: String,
  // Storing the index is necessary to preserve image order.
  val index: Int,
) {

  @Entity(tableName = "image_tags")
  data class Tag(
    @PrimaryKey
    val id: String,
    val imageUrl: String,
    val targetId: String,
    val type: String,
    val name: String,
    val path: List<String>,
  )
}

data class ImageWithTags(
  @Embedded
  val image: Image,
  @Relation(
    parentColumn = "url",
    entityColumn = "imageUrl",
  )
  val tags: List<Image.Tag>,
)
