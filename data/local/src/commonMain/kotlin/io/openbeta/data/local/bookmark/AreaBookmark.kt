package io.openbeta.data.local.bookmark

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarked_areas")
data class AreaBookmark(
  @PrimaryKey
  val id: String,
  val name: String,
  val path: List<String>,
)
