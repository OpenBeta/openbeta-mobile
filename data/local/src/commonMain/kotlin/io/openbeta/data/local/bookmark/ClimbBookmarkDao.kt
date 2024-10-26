package io.openbeta.data.local.bookmark

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ClimbBookmarkDao {

  @Query("SELECT EXISTS(SELECT * FROM bookmarked_climbs WHERE id = :id)")
  suspend fun isClimbBookmarked(id: String): Boolean

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun putClimbBookmark(bookmark: ClimbBookmark)

  @Query("DELETE FROM bookmarked_climbs WHERE id = :id")
  suspend fun deleteClimbBookmark(id: String)

  @Query("SELECT * FROM bookmarked_climbs")
  fun getAllClimbBookmarks(): Flow<List<ClimbBookmark>>
}
