package io.openbeta.data.media

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.github.michaelbull.result.get
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.launch

/**
 * Number of images in every page. Pages are cached by size, so all screens have to use the same one to share them.
 */
internal const val IMAGE_PAGE_SIZE = 20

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
  private val getPage: (after: String?) -> Flow<ErrorOr<ImagePage>>,
) : PagingSource<ImagePageKey, Image>() {

  // The cache and the network can order images differently, so pages from both can contain the same image
  private val loadedImageIds = mutableSetOf<String>()

  override fun getRefreshKey(state: PagingState<ImagePageKey, Image>) = ImagePageKey(
    imageCount = state.pages.sumOf { page -> page.data.size },
  )

  override suspend fun load(params: LoadParams<ImagePageKey>): LoadResult<ImagePageKey, Image> {
    val key = params.key ?: ImagePageKey()
    val minImageCount = params.loadSize.coerceAtLeast(key.imageCount)
    val images = mutableListOf<Image>()
    var cursor = key.after
    var error: Error? = null
    do {
      loadPage(cursor)
        .onOk { page ->
          images += page.images.filter { image -> loadedImageIds.add(image.id) }
          cursor = page.nextCursor
        }
        .onErr { error = it }
    } while (error == null && cursor != null && images.size < minImageCount)

    return if (error != null && images.isEmpty()) {
      LoadResult.Error(IllegalStateException("Failure fetching images $error"))
    } else {
      LoadResult.Page(
        data = images,
        prevKey = null,
        nextKey = cursor?.let { ImagePageKey(after = it) },
      )
    }
  }

  private suspend fun loadPage(after: String?) = if (after == null) loadFirstPage() else getPage(after).first()

  private suspend fun loadFirstPage(): ErrorOr<ImagePage> {
    val pages = getPage(null).produceIn(coroutineScope)
    val firstPage = pages.receive()
    coroutineScope.launch {
      for (page in pages) {
        if (page.get()?.images != firstPage.get()?.images) invalidate()
      }
    }
    return firstPage
  }
}
