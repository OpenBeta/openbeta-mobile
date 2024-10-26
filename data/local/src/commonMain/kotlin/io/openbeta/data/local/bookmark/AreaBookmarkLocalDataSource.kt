package io.openbeta.data.local.bookmark

import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface AreaBookmarkLocalDataSource {

  val bookmarks: Flow<Result<List<AreaBookmark>>>

  suspend fun isAreaBookmarked(id: String): Result<Boolean>

  suspend fun putAreaBookmark(bookmark: AreaBookmark): Result<Unit>

  suspend fun deleteAreaBookmark(id: String): Result<Unit>
}
