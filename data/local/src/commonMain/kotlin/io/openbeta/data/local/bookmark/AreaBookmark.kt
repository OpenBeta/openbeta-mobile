package io.openbeta.data.local.bookmark

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database entity for a bookmarked area.
 *
 * @property id Id of the bookmarked area.
 * @property name Display name of the area.
 * @property path Names of the areas from the root area down to the bookmarked area.
 */
@Entity(tableName = "bookmarked_areas")
data class AreaBookmark(
  @PrimaryKey
  val id: String,
  val name: String,
  val path: List<String>,
)
