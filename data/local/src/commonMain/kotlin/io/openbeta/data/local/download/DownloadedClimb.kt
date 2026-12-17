package io.openbeta.data.local.download

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database entity for a climb downloaded for offline use as part of a downloaded area.
 *
 * @property id Id of the climb.
 * @property name Display name of the climb.
 * @property path Names of the areas from the root area down to the area the climb is in.
 * @property grade Display grade of the climb.
 * @property types Names of the disciplines the climb can be climbed in.
 * @property ancestorIds Ids of the areas from the root area down to the area the climb is in.
 */
@Entity(tableName = "downloaded_climbs")
data class DownloadedClimb(
  @PrimaryKey
  val id: String,
  val name: String,
  val path: List<String>,
  val grade: String?,
  val types: List<String>,
  val ancestorIds: List<String>,
)
