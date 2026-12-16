package io.openbeta.data.tick

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.github.michaelbull.result.fold
import io.openbeta.data.remote.tick.TickRemoteDataSource

internal class TickPagingSource(
  private val userId: String,
  private val remoteDataSource: TickRemoteDataSource,
) : PagingSource<Int, Tick>() {

  override fun getRefreshKey(state: PagingState<Int, Tick>): Int? {
    val anchorPage = state.anchorPosition?.let(state::closestPageToPosition) ?: return null
    return anchorPage.prevKey ?: 0
  }

  override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Tick> {
    val key = params.key ?: 0
    val offset = if (params is LoadParams.Prepend) (key - params.loadSize).coerceAtLeast(0) else key
    val limit = if (params is LoadParams.Prepend) key - offset else params.loadSize

    return remoteDataSource.getTicksForUser(
      userId = userId,
      offset = offset,
      limit = limit,
    ).fold(
      success = { ticks ->
        LoadResult.Page(
          data = ticks.toDomainModels(),
          prevKey = offset.takeIf { it > 0 },
          nextKey = (offset + ticks.size).takeIf { ticks.size == limit },
        )
      },
      failure = { error -> LoadResult.Error(IllegalStateException("Failure fetching ticks for user $userId $error")) },
    )
  }
}
