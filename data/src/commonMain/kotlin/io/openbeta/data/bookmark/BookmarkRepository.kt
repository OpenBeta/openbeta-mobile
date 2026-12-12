package io.openbeta.data.bookmark

import io.openbeta.data.area.Area
import io.openbeta.data.climb.Climb
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

interface BookmarkRepository {

  val bookmarks: Flow<ErrorOr<List<Bookmark>>>

  suspend fun isAreaBookmarked(id: String): ErrorOr<Boolean>

  suspend fun bookmarkArea(area: Area): ErrorOr<Unit>

  suspend fun removeAreaBookmark(id: String): ErrorOr<Unit>

  suspend fun isClimbBookmarked(id: String): ErrorOr<Boolean>

  suspend fun bookmarkClimb(climb: Climb): ErrorOr<Unit>

  suspend fun removeClimbBookmark(id: String): ErrorOr<Unit>
}
