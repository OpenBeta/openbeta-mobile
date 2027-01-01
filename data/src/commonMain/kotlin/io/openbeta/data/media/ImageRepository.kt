package io.openbeta.data.media

import io.openbeta.data.paging.PageSource

/**
 * Repository for fetching [Image]s.
 */
interface ImageRepository {

  /**
   * @return a [PageSource] of the images of the area with the given [areaId].
   */
  fun getAreaImages(areaId: String): PageSource<String, Image>
}
