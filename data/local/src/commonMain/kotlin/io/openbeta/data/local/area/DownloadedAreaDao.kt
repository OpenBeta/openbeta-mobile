package io.openbeta.data.local.area

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface DownloadedAreaDao {

  @Query("SELECT EXISTS(SELECT * FROM downloaded_areas WHERE id = :id OR id IN (:ancestors))")
  suspend fun isAreaDownloaded(
    id: String,
    ancestors: List<String>,
  ): Boolean

  @Query("SELECT EXISTS(SELECT * FROM downloaded_areas WHERE id = :id OR id IN (:ancestors))")
  fun isAreaDownloadedFlow(
    id: String,
    ancestors: List<String>,
  ): Flow<Boolean>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun putDownloadedArea(downloadedArea: DownloadedArea)

  @Query("DELETE FROM downloaded_areas WHERE id = :id")
  suspend fun deleteDownloadedArea(id: String)

  @Query("SELECT * FROM downloaded_areas")
  fun getAllDownloadedAreas(): Flow<List<DownloadedArea>>
}
