package io.openbeta.data.remote.area

import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Remote source for the images of an area.
 */
interface AreaImageRemoteDataSource {

  /**
   * Gets a page of the images of the area with the given [areaId].
   *
   * @param after Cursor of the last image of the previous page, or null to fetch the first page.
   * @param numberPerPage Maximum number of images to fetch.
   *
   * @return a flow of the page of images, which emits again if a newer version of the page is loaded.
   */
  fun getImages(
    areaId: String,
    after: String? = null,
    numberPerPage: Int,
  ): Flow<ErrorOr<AreaImagesQuery.MediaPagination>>
}
