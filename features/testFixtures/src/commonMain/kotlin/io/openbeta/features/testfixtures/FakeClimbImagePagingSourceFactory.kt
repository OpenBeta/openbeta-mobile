package io.openbeta.features.testfixtures

import androidx.paging.PagingSource
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImagePageKey

/**
 * [ClimbImagePagingSourceFactory] that records which climbs images were requested for.
 */
class FakeClimbImagePagingSourceFactory : ClimbImagePagingSourceFactory {

  /**
   * Ids of climbs whose images were requested, oldest first.
   */
  val requestedClimbIds = mutableListOf<String>()

  override fun createPagingSource(climbId: String): PagingSource<ImagePageKey, Image> {
    requestedClimbIds += climbId
    return FakeImagePagingSource()
  }
}
