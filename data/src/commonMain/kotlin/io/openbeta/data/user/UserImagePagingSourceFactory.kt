package io.openbeta.data.user

import androidx.paging.PagingSource
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImagePageKey

/**
 * Creates [PagingSource]s for the images uploaded by a user.
 */
interface UserImagePagingSourceFactory {

  /**
   * @return a new [PagingSource] for the images uploaded by the user with the given [userId].
   */
  fun createPagingSource(userId: String): PagingSource<ImagePageKey, Image>
}
