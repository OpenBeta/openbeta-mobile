package io.openbeta.data.climb

import androidx.paging.PagingSource
import io.openbeta.data.media.Image

interface ClimbImagePagingSourceFactory {

  fun createPagingSource(climbId: String): PagingSource<String, Image>
}
