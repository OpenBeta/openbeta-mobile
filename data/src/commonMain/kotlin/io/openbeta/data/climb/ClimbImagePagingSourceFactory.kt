package io.openbeta.data.climb

import app.cash.paging.PagingSource
import io.openbeta.data.media.Image

interface ClimbImagePagingSourceFactory {

  fun createPagingSource(climbId: String): PagingSource<String, Image>
}
