package io.openbeta.data.bookmark

import io.openbeta.data.area.Area
import io.openbeta.data.climb.Climb
import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface BookmarkRepository {

  val bookmarks: Flow<Result<List<Bookmark>>>

  suspend fun isAreaBookmarked(id: String): Result<Boolean>

  suspend fun bookmarkArea(area: Area): Result<Unit>

  suspend fun removeAreaBookmark(id: String): Result<Unit>

  suspend fun isClimbBookmarked(id: String): Result<Boolean>

  suspend fun bookmarkClimb(climb: Climb): Result<Unit>

  suspend fun removeClimbBookmark(id: String): Result<Unit>
}
