package io.openbeta.data.area

import androidx.paging.PagingSource
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImagePageKey

/**
 * Creates [PagingSource]s for the images of an area.
 */
interface AreaImagePagingSourceFactory {

  /**
   * @return a new [PagingSource] for the images of the area with the given [areaId].
   */
  fun createPagingSource(areaId: String): PagingSource<ImagePageKey, Image>
}
