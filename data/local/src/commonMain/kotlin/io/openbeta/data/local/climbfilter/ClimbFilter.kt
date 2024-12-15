package io.openbeta.data.local.climbfilter

import androidx.room.Entity
import androidx.room.PrimaryKey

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
