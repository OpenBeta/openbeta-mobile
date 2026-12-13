package io.openbeta.data.local.climbfilter

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database entity for the climb filter the user has set. Only one filter is stored at a time.
 *
 * @property id Primary key of the filter. Always 0 since only one filter is stored.
 * @property minRopeGrade Name of the lowest grade of roped climbs to show.
 * @property maxRopeGrade Name of the highest grade of roped climbs to show.
 * @property minBoulderGrade Name of the lowest grade of boulder problems to show.
 * @property maxBoulderGrade Name of the highest grade of boulder problems to show.
 * @property type Name of the discipline of roped climbs to show.
 * @property pitches Name of the number of pitches of roped climbs to show.
 */
@Entity(tableName = "climb_filter")
data class ClimbFilter(
  @PrimaryKey
  val id: Int = 0,
  val minRopeGrade: String,
  val maxRopeGrade: String,
  val minBoulderGrade: String,
  val maxBoulderGrade: String,
  val type: String,
  val pitches: String,
)
