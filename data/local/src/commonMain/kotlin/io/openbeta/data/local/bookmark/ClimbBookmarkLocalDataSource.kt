package io.openbeta.data.local.bookmark

import io.openbeta.util.common.result.Result

interface ClimbBookmarkLocalDataSource {

  suspend fun isClimbBookmarked(id: String): Result<Boolean>

  suspend fun putClimbBookmark(bookmark: ClimbBookmark): Result<Unit>

  suspend fun deleteClimbBookmark(id: String): Result<Unit>

  suspend fun getAllClimbBookmarks(): Result<List<ClimbBookmark>>
}
