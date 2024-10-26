package io.openbeta.data.local.bookmark

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
internal interface AreaBookmarkDao {

  @Query("SELECT EXISTS(SELECT * FROM bookmarked_areas WHERE id = :id)")
  suspend fun isAreaBookmarked(id: String): Boolean

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun putAreaBookmark(bookmark: AreaBookmark)

  @Query("DELETE FROM bookmarked_areas WHERE id = :id")
  suspend fun deleteAreaBookmark(id: String)

  @Query("SELECT * FROM bookmarked_areas")
  suspend fun getAllAreaBookmarks(): List<AreaBookmark>
}
