package io.openbeta.data.media

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.github.michaelbull.result.fold
import com.github.michaelbull.result.get
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.launch

/**
 * A page of images.
 *
 * @property images Images in the page.
 * @property nextCursor Cursor to load the next page after, or null if this is the last page.
 */
internal data class ImagePage(
  val images: List<Image>,
  val nextCursor: String?,
)

/**
 * [PagingSource] that is invalidated when a newer version of the first page has different images.
 *
 * @param getPage Gets a flow of the page of images after a cursor, or of the first page if the cursor is null.
 */
internal class ImagePagingSource(
  private val coroutineScope: CoroutineScope,
  private val getPage: (after: String?, numberPerPage: Int) -> Flow<ErrorOr<ImagePage>>,
) : PagingSource<String, Image>() {

  // The cache and the network can order images differently, so pages from both can contain the same image
  private val loadedImageIds = mutableSetOf<String>()

  override fun getRefreshKey(state: PagingState<String, Image>): String? = null

  override suspend fun load(params: LoadParams<String>): LoadResult<String, Image> = loadPage(
    after = params.key,
    numberPerPage = params.loadSize,
  ).fold(
    success = { page ->
      LoadResult.Page(
        data = page.images.filter { image -> loadedImageIds.add(image.id) },
        prevKey = null,
        nextKey = page.nextCursor,
      )
    },
    failure = { error -> LoadResult.Error(IllegalStateException("Failure fetching images $error")) },
  )

  private suspend fun loadPage(
    after: String?,
    numberPerPage: Int,
  ) = if (after == null) loadFirstPage(numberPerPage) else getPage(after, numberPerPage).first()

  private suspend fun loadFirstPage(numberPerPage: Int): ErrorOr<ImagePage> {
    val pages = getPage(null, numberPerPage).produceIn(coroutineScope)
    val firstPage = pages.receive()
    coroutineScope.launch {
      for (page in pages) {
        if (page.get()?.images != firstPage.get()?.images) invalidate()
      }
    }
    return firstPage
  }
}
