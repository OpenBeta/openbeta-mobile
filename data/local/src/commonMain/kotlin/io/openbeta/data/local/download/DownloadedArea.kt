package io.openbeta.data.local.download

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database entity for an area downloaded for offline use, either on its own or as part of an area above it.
 *
 * @property id Id of the area.
 * @property name Display name of the area.
 * @property path Names of the areas from the root area down to the area.
 * @property ancestorIds Ids of the areas from the root area down to the area.
 * @property totalClimbs Number of climbs in the area and its sub-areas.
 * @property imageByteSum Total size in bytes of all images in the area and its sub-areas.
 * @property includesImages Whether the images of the area were downloaded with it.
 * @property lastUpdated Epoch milliseconds of when the area was last downloaded.
 */
@Entity(tableName = "downloaded_areas")
data class DownloadedArea(
  @PrimaryKey
  val id: String,
  val name: String,
  val path: List<String>,
  val ancestorIds: List<String>,
  val totalClimbs: Int,
  val imageByteSum: Long,
  val includesImages: Boolean,
  val lastUpdated: Long,
)
