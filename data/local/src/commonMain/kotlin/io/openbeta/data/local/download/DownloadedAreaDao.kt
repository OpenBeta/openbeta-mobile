package io.openbeta.data.local.download

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface DownloadedAreaDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun putDownloadedArea(downloadedArea: DownloadedArea)

  @Query("SELECT * FROM downloaded_areas")
  fun getAllDownloadedAreas(): Flow<List<DownloadedArea>>
}
