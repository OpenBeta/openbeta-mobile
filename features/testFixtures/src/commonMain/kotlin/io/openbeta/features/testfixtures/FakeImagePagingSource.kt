package io.openbeta.features.testfixtures

import androidx.paging.PagingSource
import androidx.paging.PagingState
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImagePageKey

/**
 * [PagingSource] without any images.
 */
internal class FakeImagePagingSource : PagingSource<ImagePageKey, Image>() {

  override fun getRefreshKey(state: PagingState<ImagePageKey, Image>): ImagePageKey? = null

  override suspend fun load(params: LoadParams<ImagePageKey>): LoadResult<ImagePageKey, Image> = LoadResult.Page(
    data = emptyList(),
    prevKey = null,
    nextKey = null,
  )
}
