package io.openbeta.data.remote.climb

import io.openbeta.data.remote.ClimbImagesQuery
import io.openbeta.util.common.result.ErrorOr

/**
 * Remote source for the images of a climb.
 */
interface ClimbImageRemoteDataSource {

  /**
   * Fetches a page of the images of the climb with the given [climbId].
   *
   * @param after Cursor of the last image of the previous page, or null to fetch the first page.
   * @param numberPerPage Maximum number of images to fetch.
   *
   * @return an [ErrorOr] with the page of images.
   */
  suspend fun getImages(
    climbId: String,
    after: String? = null,
    numberPerPage: Int,
  ): ErrorOr<ClimbImagesQuery.MediaPagination>
}
