package io.openbeta.data.media

import androidx.paging.PagingSource
import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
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

    assertIs<LoadResult.Error<String, Image>>(pagingSource.refresh())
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
    assertEquals("2", assertIs<LoadResult.Page<String, Image>>(result).nextKey)
  }

  private fun createPagingSource() =
    ImagePagingSource(CoroutineScope(testDispatcher)) { after -> pages.getValue(after).asFlow() }

  private suspend fun PagingSource<String, Image>.refresh(loadSize: Int = 1) = load(
    LoadParams.Refresh(
      key = null,
      loadSize = loadSize,
      placeholdersEnabled = false,
    ),
  )

  private suspend fun PagingSource<String, Image>.append(after: String) = load(
    LoadParams.Append(
      key = after,
      loadSize = 1,
      placeholdersEnabled = false,
    ),
  )

  private fun LoadResult<String, Image>.imageIds() =
    assertIs<LoadResult.Page<String, Image>>(this).data.map { image -> image.id }

  private fun imagePage(
    vararg ids: String,
    nextCursor: String? = null,
  ) = Ok(
    ImagePage(
      images = ids.map { id ->
        Image(
          id = id,
          url = "url",
          username = "username",
          userId = "user",
          tags = emptyList(),
        )
      },
      nextCursor = nextCursor,
    ),
  )
}
