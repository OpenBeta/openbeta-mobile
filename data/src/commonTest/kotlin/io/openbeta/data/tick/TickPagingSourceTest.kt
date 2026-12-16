package io.openbeta.data.tick

import androidx.paging.PagingConfig
import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import androidx.paging.PagingState
import io.openbeta.data.testfixtures.remote.FakeTickRemoteDataSource
import io.openbeta.data.testfixtures.remote.tickFragment
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

private val remoteTicks = List(5) { index ->
  tickFragment(
    id = "tick-$index",
    dateClimbed = 5_000L - index,
    userId = "user",
  )
}
private val ticks = remoteTicks.toDomainModels()

class TickPagingSourceTest {

  private val remoteDataSource = FakeTickRemoteDataSource().apply {
    setTicks(
      userId = "user",
      ticks = remoteTicks,
    )
  }
  private val pagingSource = TickPagingSource(
    userId = "user",
    remoteDataSource = remoteDataSource,
  )

  @Test
  fun refreshLoadsFromStart() = runTest {
    assertEquals(
      LoadResult.Page(
        data = ticks.subList(
          fromIndex = 0,
          toIndex = 2,
        ),
        prevKey = null,
        nextKey = 2,
      ),
      pagingSource.load(
        LoadParams.Refresh(
          key = null,
          loadSize = 2,
          placeholdersEnabled = false,
        ),
      ),
    )
  }

  @Test
  fun appendLoadsFromKey() = runTest {
    assertEquals(
      LoadResult.Page(
        data = ticks.subList(
          fromIndex = 2,
          toIndex = 4,
        ),
        prevKey = 2,
        nextKey = 4,
      ),
      pagingSource.load(
        LoadParams.Append(
          key = 2,
          loadSize = 2,
          placeholdersEnabled = false,
        ),
      ),
    )
  }

  @Test
  fun lastPageHasNoNextKey() = runTest {
    assertEquals(
      LoadResult.Page(
        data = ticks.subList(
          fromIndex = 4,
          toIndex = 5,
        ),
        prevKey = 4,
        nextKey = null,
      ),
      pagingSource.load(
        LoadParams.Append(
          key = 4,
          loadSize = 2,
          placeholdersEnabled = false,
        ),
      ),
    )
  }

  @Test
  fun prependLoadsTicksBeforeKey() = runTest {
    assertEquals(
      LoadResult.Page(
        data = ticks.subList(
          fromIndex = 1,
          toIndex = 3,
        ),
        prevKey = 1,
        nextKey = 3,
      ),
      pagingSource.load(
        LoadParams.Prepend(
          key = 3,
          loadSize = 2,
          placeholdersEnabled = false,
        ),
      ),
    )
  }

  @Test
  fun prependStopsAtFirstTick() = runTest {
    assertEquals(
      LoadResult.Page(
        data = ticks.subList(
          fromIndex = 0,
          toIndex = 1,
        ),
        prevKey = null,
        nextKey = 1,
      ),
      pagingSource.load(
        LoadParams.Prepend(
          key = 1,
          loadSize = 2,
          placeholdersEnabled = false,
        ),
      ),
    )
  }

  @Test
  fun undatedTicksAreLeftOutWithoutShiftingKeys() = runTest {
    remoteDataSource.setTicks(
      userId = "user",
      ticks = listOf(
        remoteTicks[0],
        tickFragment(
          id = "undated",
          dateClimbed = null,
          userId = "user",
        ),
        remoteTicks[1],
      ),
    )

    assertEquals(
      LoadResult.Page(
        data = ticks.subList(
          fromIndex = 0,
          toIndex = 1,
        ),
        prevKey = null,
        nextKey = 2,
      ),
      pagingSource.load(
        LoadParams.Refresh(
          key = null,
          loadSize = 2,
          placeholdersEnabled = false,
        ),
      ),
    )
  }

  @Test
  fun failureIsReturnedAsError() = runTest {
    remoteDataSource.userTicksError = Error.Network

    assertIs<LoadResult.Error<Int, Tick>>(
      pagingSource.load(
        LoadParams.Refresh(
          key = null,
          loadSize = 2,
          placeholdersEnabled = false,
        ),
      ),
    )
  }

  @Test
  fun refreshKeyIsStartOfAnchorPage() {
    val state = PagingState(
      pages = listOf(
        LoadResult.Page(
          data = ticks.subList(
            fromIndex = 0,
            toIndex = 2,
          ),
          prevKey = null,
          nextKey = 2,
        ),
        LoadResult.Page(
          data = ticks.subList(
            fromIndex = 2,
            toIndex = 4,
          ),
          prevKey = 2,
          nextKey = 4,
        ),
      ),
      anchorPosition = 3,
      config = PagingConfig(pageSize = 2),
      leadingPlaceholderCount = 0,
    )

    assertEquals(2, pagingSource.getRefreshKey(state))
  }
}
