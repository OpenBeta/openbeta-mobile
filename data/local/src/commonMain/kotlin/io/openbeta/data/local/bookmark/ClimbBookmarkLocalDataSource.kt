package io.openbeta.data.local.bookmark

import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface ClimbBookmarkLocalDataSource {

  val bookmarks: Flow<Result<List<ClimbBookmark>>>

  suspend fun isClimbBookmarked(id: String): Result<Boolean>

  suspend fun putClimbBookmark(bookmark: ClimbBookmark): Result<Unit>

  suspend fun deleteClimbBookmark(id: String): Result<Unit>
}
