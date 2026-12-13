package io.openbeta.data.local.bookmark

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database entity for a bookmarked climb.
 *
 * @property id Id of the bookmarked climb.
 * @property name Display name of the climb.
 * @property path Names of the areas from the root area down to the area the climb is in.
 * @property grade Display grade of the climb.
 * @property types Names of the disciplines the climb can be climbed in.
 */
@Entity(tableName = "bookmarked_climbs")
data class ClimbBookmark(
  @PrimaryKey
  val id: String,
  val name: String,
  val path: List<String>,
  val grade: String?,
  val types: List<String>,
)
