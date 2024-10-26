package io.openbeta.data.local.bookmark

import io.openbeta.util.common.result.Result

interface AreaBookmarkLocalDataSource {

  suspend fun isAreaBookmarked(id: String): Result<Boolean>

  suspend fun putAreaBookmark(bookmark: AreaBookmark): Result<Unit>

  suspend fun deleteAreaBookmark(id: String): Result<Unit>

  suspend fun getAllAreaBookmarks(): Result<List<AreaBookmark>>
}
