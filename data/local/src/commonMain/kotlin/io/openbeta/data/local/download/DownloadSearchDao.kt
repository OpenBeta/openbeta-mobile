package io.openbeta.data.local.download

import androidx.room.Dao
import androidx.room.Query

@Dao
internal interface DownloadSearchDao {

  @Query("SELECT * FROM downloaded_areas WHERE name LIKE '%' || :query || '%' ORDER BY name")
  suspend fun searchDownloadedAreas(query: String): List<DownloadedArea>

  @Query("SELECT * FROM downloaded_climbs WHERE name LIKE '%' || :query || '%' ORDER BY name")
  suspend fun searchDownloadedClimbs(query: String): List<DownloadedClimb>
}
