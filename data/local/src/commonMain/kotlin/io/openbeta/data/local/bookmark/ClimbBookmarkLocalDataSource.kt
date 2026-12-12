package io.openbeta.data.local.bookmark

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

interface ClimbBookmarkLocalDataSource {

  val bookmarks: Flow<ErrorOr<List<ClimbBookmark>>>

  suspend fun isClimbBookmarked(id: String): ErrorOr<Boolean>

  suspend fun putClimbBookmark(bookmark: ClimbBookmark): ErrorOr<Unit>

  suspend fun deleteClimbBookmark(id: String): ErrorOr<Unit>
}
