package io.openbeta.data.local.climb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import androidx.room.Transaction

@Dao
internal interface ClimbDao {

  @Transaction
  @Query("SELECT * FROM climbs")
  suspend fun getAll(): List<ClimbWithPitchesAndImages>

  @Transaction
  @Query("SELECT * FROM climbs WHERE id = :id")
  suspend fun getClimbById(id: String): ClimbWithPitchesAndImages?

  @Insert(onConflict = REPLACE)
  suspend fun putClimbs(climb: List<Climb>)

  @Insert(onConflict = REPLACE)
  suspend fun putClimb(climb: Climb)

  @Insert(onConflict = REPLACE)
  suspend fun putPitches(pitches: List<Pitch>)
}
