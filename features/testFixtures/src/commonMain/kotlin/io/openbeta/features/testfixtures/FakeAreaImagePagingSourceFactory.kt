package io.openbeta.features.testfixtures

import androidx.paging.PagingSource
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImagePageKey

/**
 * [AreaImagePagingSourceFactory] that records which areas images were requested for.
 */
class FakeAreaImagePagingSourceFactory : AreaImagePagingSourceFactory {

  /**
   * Ids of areas whose images were requested, oldest first.
   */
  val requestedAreaIds = mutableListOf<String>()

  override fun createPagingSource(areaId: String): PagingSource<ImagePageKey, Image> {
    requestedAreaIds += areaId
    return FakeImagePagingSource()
  }
}
