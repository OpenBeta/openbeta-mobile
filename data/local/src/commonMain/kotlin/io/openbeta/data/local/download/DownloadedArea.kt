package io.openbeta.data.local.download

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database entity for an area downloaded for offline use.
 *
 * @property id Id of the downloaded area.
 * @property name Display name of the area.
 * @property path Names of the areas from the root area down to the downloaded area.
 * @property ancestorIds Ids of the areas from the root area down to the downloaded area.
 */
@Entity(tableName = "downloaded_areas")
data class DownloadedArea(
  @PrimaryKey
  val id: String,
  val name: String,
  val path: List<String>,
  val ancestorIds: List<String>,
)
