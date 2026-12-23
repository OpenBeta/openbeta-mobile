package io.openbeta.data.climb

import androidx.paging.PagingSource
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImagePageKey

/**
 * Creates [PagingSource]s for the images of a climb.
 */
interface ClimbImagePagingSourceFactory {

  /**
   * @return a new [PagingSource] for the images of the climb with the given [climbId].
   */
  fun createPagingSource(climbId: String): PagingSource<ImagePageKey, Image>
}
