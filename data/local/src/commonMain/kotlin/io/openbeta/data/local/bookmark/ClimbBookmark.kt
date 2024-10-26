package io.openbeta.data.local.bookmark

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarked_climbs")
data class ClimbBookmark(
  @PrimaryKey
  val id: String,
  val name: String,
  val path: List<String>,
  val grade: String?,
  val types: List<String>,
)
