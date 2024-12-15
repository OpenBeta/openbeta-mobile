package io.openbeta.data.local.climbfilter

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ClimbFilterDao {

  @Query("SELECT * FROM climb_filter LIMIT 1")
  fun getClimbFilter(): Flow<ClimbFilter?>

  @Insert(onConflict = REPLACE)
  suspend fun putClimbFilter(climbFilter: ClimbFilter)

  @Query("DELETE FROM climb_filter")
  suspend fun deleteClimbFilter()
}
