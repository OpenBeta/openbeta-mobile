package io.openbeta.data.remote.area

import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.util.common.result.ErrorOr

/**
 * Remote source for the images of an area.
 */
interface AreaImageRemoteDataSource {

  /**
   * Fetches a page of the images of the area with the given [areaId].
   *
   * @param after Cursor of the last image of the previous page, or null to fetch the first page.
   * @param numberPerPage Maximum number of images to fetch.
   *
   * @return an [ErrorOr] with the page of images.
   */
  suspend fun getImages(
    areaId: String,
    after: String? = null,
    numberPerPage: Int,
  ): ErrorOr<AreaImagesQuery.MediaPagination>
}
