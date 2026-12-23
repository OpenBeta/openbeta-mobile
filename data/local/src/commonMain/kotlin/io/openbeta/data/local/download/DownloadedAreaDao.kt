package io.openbeta.data.local.download

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal interface DownloadedAreaDao {

  @Query("SELECT EXISTS(SELECT * FROM downloaded_areas WHERE id IN (:ids))")
  fun isAnyAreaDownloaded(ids: List<String>): Flow<Boolean>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun putDownloadedAreas(downloadedAreas: List<DownloadedArea>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun putDownloadedClimbs(downloadedClimbs: List<DownloadedClimb>)

  @Transaction
  suspend fun putDownload(
    downloadedAreas: List<DownloadedArea>,
    downloadedClimbs: List<DownloadedClimb>,
  ) {
    // Clears sub-areas and climbs that no longer exist in the new download
    downloadedAreas.withoutSubAreas().forEach { area -> deleteDownload(area.id) }
    putDownloadedAreas(downloadedAreas)
    putDownloadedClimbs(downloadedClimbs)
  }

  @Query("DELETE FROM downloaded_areas WHERE ',' || ancestorIds || ',' LIKE '%,' || :id || ',%'")
  suspend fun deleteDownloadedAreas(id: String)

  @Query("DELETE FROM downloaded_climbs WHERE ',' || ancestorIds || ',' LIKE '%,' || :id || ',%'")
  suspend fun deleteDownloadedClimbs(id: String)

  @Transaction
  suspend fun deleteDownload(id: String) {
    deleteDownloadedAreas(id)
    deleteDownloadedClimbs(id)
  }

  @Query("SELECT id FROM downloaded_areas WHERE id IN (:ids) UNION SELECT id FROM downloaded_climbs WHERE id IN (:ids)")
  suspend fun getDownloadedIds(ids: List<String>): List<String>

  @Query("SELECT * FROM downloaded_areas")
  fun getAllDownloadedAreas(): Flow<List<DownloadedArea>>
}
