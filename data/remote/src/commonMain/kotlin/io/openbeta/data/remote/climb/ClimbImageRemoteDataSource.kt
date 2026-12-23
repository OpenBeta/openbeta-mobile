package io.openbeta.data.remote.climb

import io.openbeta.data.remote.ClimbImagesQuery
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Remote source for the images of a climb.
 */
interface ClimbImageRemoteDataSource {

  /**
   * Gets a page of the images of the climb with the given [climbId].
   *
   * @param after Cursor of the last image of the previous page, or null to fetch the first page.
   * @param numberPerPage Maximum number of images to fetch.
   *
   * @return a flow of the page of images, which emits again if a newer version of the page is loaded.
   */
  fun getImages(
    climbId: String,
    after: String? = null,
    numberPerPage: Int,
  ): Flow<ErrorOr<ClimbImagesQuery.MediaPagination>>
}
