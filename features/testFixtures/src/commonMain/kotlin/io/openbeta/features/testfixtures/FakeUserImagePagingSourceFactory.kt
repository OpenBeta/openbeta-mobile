package io.openbeta.features.testfixtures

import androidx.paging.PagingSource
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImagePageKey
import io.openbeta.data.user.UserImagePagingSourceFactory

/**
 * [UserImagePagingSourceFactory] that records which users images were requested for.
 */
class FakeUserImagePagingSourceFactory : UserImagePagingSourceFactory {

  /**
   * Ids of users whose images were requested, oldest first.
   */
  val requestedUserIds = mutableListOf<String>()

  override fun createPagingSource(userId: String): PagingSource<ImagePageKey, Image> {
    requestedUserIds += userId
    return FakeImagePagingSource()
  }
}
