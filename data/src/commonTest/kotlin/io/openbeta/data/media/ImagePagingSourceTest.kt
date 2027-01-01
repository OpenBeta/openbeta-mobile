package io.openbeta.data.media

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import androidx.paging.PagingState
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ImagePagingSourceTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val pages = mutableMapOf<String?, List<ErrorOr<ImagePage>>>()
  private val pagingSource = createPagingSource()

  @Test
  fun newerPageWithSameImagesDoesNotInvalidate() = runTest(testDispatcher) {
    pages[null] = listOf(
      imagePage("1", "2", nextCursor = "cache"),
      imagePage("1", "2", nextCursor = "server"),
    )

    assertEquals(listOf("1", "2"), pagingSource.refresh().imageIds())
    assertFalse(pagingSource.invalid)
  }

  @Test
  fun newerPageWithDifferentImagesInvalidates() = runTest(testDispatcher) {
    pages[null] = listOf(
      imagePage("1"),
      imagePage("2", "1"),
    )

    assertEquals(listOf("1"), pagingSource.refresh().imageIds())
    assertTrue(pagingSource.invalid)
  }

  @Test
  fun failureIsReturnedAsError() = runTest(testDispatcher) {
    pages[null] = listOf(Err(Error.Network))

    assertIs<LoadResult.Error<ImagePageKey, Image>>(pagingSource.refresh())
  }

  @Test
  fun imagesInMultiplePagesAreOnlyLoadedOnce() = runTest(testDispatcher) {
    pages[null] = listOf(imagePage("1", "2", nextCursor = "2"))
    pages["2"] = listOf(imagePage("2", "3"))

    assertEquals(listOf("1", "2"), pagingSource.refresh().imageIds())
    assertEquals(listOf("3"), pagingSource.append("2").imageIds())
  }

  @Test
  fun pagesAreLoadedUntilLoadSizeIsReached() = runTest(testDispatcher) {
    pages[null] = listOf(imagePage("1", "2", nextCursor = "2"))
    pages["2"] = listOf(imagePage("3", "4", nextCursor = "4"))

    assertEquals(listOf("1", "2", "3", "4"), pagingSource.refresh(loadSize = 3).imageIds())
  }

  @Test
  fun failureAfterFirstPageKeepsLoadedImages() = runTest(testDispatcher) {
    pages[null] = listOf(imagePage("1", "2", nextCursor = "2"))
    pages["2"] = listOf(Err(Error.Network))

    val result = pagingSource.refresh(loadSize = 3)

    assertEquals(listOf("1", "2"), result.imageIds())
    assertEquals(ImagePageKey(after = "2"), assertIs<LoadResult.Page<ImagePageKey, Image>>(result).nextKey)
  }

  @Test
  fun refreshLoadsAllPreviouslyLoadedImages() = runTest(testDispatcher) {
    pages[null] = listOf(imagePage("1", nextCursor = "1"))
    pages["1"] = listOf(imagePage("2", nextCursor = "2"))
    val state = PagingState(
      pages = listOf(
        assertIs<LoadResult.Page<ImagePageKey, Image>>(pagingSource.refresh()),
        assertIs<LoadResult.Page<ImagePageKey, Image>>(pagingSource.append("1")),
      ),
      anchorPosition = 1,
      config = PagingConfig(pageSize = 1),
      leadingPlaceholderCount = 0,
    )
    val newPagingSource = createPagingSource()

    val result = newPagingSource.refresh(key = newPagingSource.getRefreshKey(state))

    assertEquals(listOf("1", "2"), result.imageIds())
  }

  private fun createPagingSource() =
    ImagePagingSource(CoroutineScope(testDispatcher)) { after -> pages.getValue(after).asFlow() }

  private suspend fun PagingSource<ImagePageKey, Image>.refresh(
    key: ImagePageKey? = null,
    loadSize: Int = 1,
  ) = load(
    LoadParams.Refresh(
      key = key,
      loadSize = loadSize,
      placeholdersEnabled = false,
    ),
  )

  private suspend fun PagingSource<ImagePageKey, Image>.append(after: String) = load(
    LoadParams.Append(
      key = ImagePageKey(after = after),
      loadSize = 1,
      placeholdersEnabled = false,
    ),
  )

  private fun LoadResult<ImagePageKey, Image>.imageIds() =
    assertIs<LoadResult.Page<ImagePageKey, Image>>(this).data.map { image -> image.id }

  private fun imagePage(
    vararg ids: String,
    nextCursor: String? = null,
  ) = Ok(
    ImagePage(
      images = ids.map { id ->
        Image(
          id = id,
          url = "url",
          mediumUrl = "mediumUrl",
          userId = "user",
          userDisplayName = null,
          username = "username",
          userAvatar = null,
          description = null,
          tags = emptyList(),
        )
      },
      nextCursor = nextCursor,
    ),
  )
}
