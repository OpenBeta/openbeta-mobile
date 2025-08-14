package io.openbeta.data.local.area

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloaded_areas")
data class DownloadedArea(
  @PrimaryKey
  val id: String,
  val name: String,
  val path: List<String>,
  val ancestors: List<String>,
)
