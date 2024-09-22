package io.openbeta.data.local.climb

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pitches")
data class Pitch(
  @PrimaryKey(autoGenerate = true)
  val id: Int = -1,
  val climbId: String,
  val pitchNumber: Int,
  val description: String,
  val length: Int?,
  val boltCount: Int?,
  val grade: String?,
  val types: List<String>?,
)
