package io.openbeta.data.area

import androidx.paging.PagingSource
import io.openbeta.data.media.Image

interface AreaImagePagingSourceFactory {

  fun createPagingSource(areaId: String): PagingSource<String, Image>
}
