package io.openbeta.data.local.area

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import androidx.room.Transaction

@Dao
internal interface AreaDao {

  @Transaction
  @Query("SELECT * FROM areas")
  suspend fun getAllAreas(): List<AreaWithClimbsChildrenAndImages>

  @Transaction
  @Query("SELECT * FROM areas WHERE id = :areaId")
  suspend fun getAreaById(areaId: String): AreaWithClimbsChildrenAndImages?

  @Insert(onConflict = REPLACE)
  suspend fun putAreas(area: List<Area>)

  @Insert(onConflict = REPLACE)
  suspend fun putArea(area: Area)

  @Insert(onConflict = REPLACE)
  suspend fun putAreaChildren(children: List<Child>)
}
