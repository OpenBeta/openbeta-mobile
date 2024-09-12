package io.openbeta.data.local.climb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
internal interface ClimbDao {

  @Transaction
  @Query("SELECT * FROM climbs")
  suspend fun getAll(): List<ClimbWithPitches>

  @Transaction
  @Query("SELECT * FROM climbs WHERE id = :id")
  suspend fun getClimbById(id: String): ClimbWithPitches?

  @Insert
  suspend fun insertAllClimbs(climb: List<Climb>)

  @Insert
  suspend fun insertClimb(climb: Climb)

  @Insert
  suspend fun insertPitches(pitches: List<Pitch>)
}
