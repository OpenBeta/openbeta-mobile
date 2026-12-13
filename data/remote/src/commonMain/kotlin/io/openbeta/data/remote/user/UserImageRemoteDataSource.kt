package io.openbeta.data.remote.user

import io.openbeta.data.remote.UserMediaQuery
import io.openbeta.util.common.result.ErrorOr

/**
 * Remote source for the images uploaded by a user.
 */
interface UserImageRemoteDataSource {

  /**
   * Fetches a page of the images uploaded by the user with the given [userId].
   *
   * @param after Cursor of the last image of the previous page, or null to fetch the first page.
   * @param numberPerPage Maximum number of images to fetch.
   *
   * @return an [ErrorOr] with the page of images.
   */
  suspend fun getImages(
    userId: String,
    after: String? = null,
    numberPerPage: Int,
  ): ErrorOr<UserMediaQuery.GetUserMediaPagination>
}
