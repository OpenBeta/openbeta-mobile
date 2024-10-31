package io.openbeta.data.local.media

import androidx.room.Entity

@Entity(primaryKeys = ["id", "url"])
data class ImageClimbCrossRef(
  val id: String,
  val url: String,
)
