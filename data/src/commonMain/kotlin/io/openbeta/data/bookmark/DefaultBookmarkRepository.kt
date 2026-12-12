package io.openbeta.data.bookmark

import com.github.michaelbull.result.zip
import io.openbeta.data.area.Area
import io.openbeta.data.climb.Climb
import io.openbeta.data.local.bookmark.AreaBookmarkLocalDataSource
import io.openbeta.data.local.bookmark.ClimbBookmarkLocalDataSource
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultBookmarkRepository(
  private val areaBookmarkLocalDataSource: AreaBookmarkLocalDataSource,
  private val climbBookmarkLocalDataSource: ClimbBookmarkLocalDataSource,
  private val coroutineContext: CoroutineContext,
) : BookmarkRepository {

  override val bookmarks = combine(
    areaBookmarkLocalDataSource.bookmarks,
    climbBookmarkLocalDataSource.bookmarks,
  ) { areaBookmarksResult, climbBookmarksResult ->
    zip(
      { areaBookmarksResult },
      { climbBookmarksResult },
    ) { areaBookmarks, climbBookmarks ->
      areaBookmarks.map { it.toDomainModel() } + climbBookmarks.map { it.toDomainModel() }
    }
  }.flowOn(coroutineContext)

  override suspend fun isAreaBookmarked(id: String) = withContext(coroutineContext) {
    areaBookmarkLocalDataSource.isAreaBookmarked(id)
  }

  override suspend fun bookmarkArea(area: Area) = withContext(coroutineContext) {
    areaBookmarkLocalDataSource.putAreaBookmark(area.toBookmark())
  }

  override suspend fun removeAreaBookmark(id: String) = withContext(coroutineContext) {
    areaBookmarkLocalDataSource.deleteAreaBookmark(id)
  }

  override suspend fun isClimbBookmarked(id: String) = withContext(coroutineContext) {
    climbBookmarkLocalDataSource.isClimbBookmarked(id)
  }

  override suspend fun bookmarkClimb(climb: Climb) = withContext(coroutineContext) {
    climbBookmarkLocalDataSource.putClimbBookmark(climb.toBookmark())
  }

  override suspend fun removeClimbBookmark(id: String) = withContext(coroutineContext) {
    climbBookmarkLocalDataSource.deleteClimbBookmark(id)
  }
}
