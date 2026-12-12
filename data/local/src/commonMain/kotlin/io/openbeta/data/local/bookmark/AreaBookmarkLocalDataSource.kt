package io.openbeta.data.local.bookmark

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

interface AreaBookmarkLocalDataSource {

  val bookmarks: Flow<ErrorOr<List<AreaBookmark>>>

  suspend fun isAreaBookmarked(id: String): ErrorOr<Boolean>

  suspend fun putAreaBookmark(bookmark: AreaBookmark): ErrorOr<Unit>

  suspend fun deleteAreaBookmark(id: String): ErrorOr<Unit>
}
