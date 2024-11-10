package io.openbeta.data.local.media

import androidx.room.Entity
import androidx.room.Index

@Entity(
  primaryKeys = ["id", "url"],
  indices = [Index(value = ["url"])],
)
data class ImageClimbCrossRef(
  val id: String,
  val url: String,
)
