package io.openbeta.data.remote.area

import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Remote source for the images of an area.
 */
interface AreaImageRemoteDataSource {

  /**
   * @return a flow of all images of the area with the given [areaId] that are in the cache, which emits every time they
   * change.
   */
  fun watchCachedImages(areaId: String): Flow<AreaImagesQuery.MediaPagination>

  /**
   * Loads a page of the images of the area with the given [areaId] from the network and adds it to the cached images.
   *
   * @param after Cursor of the last image of the previous page, or null to load the first page.
   *
   * @return an [ErrorOr] with all images of the area that are in the cache.
   */
  suspend fun loadImages(
    areaId: String,
    after: String?,
  ): ErrorOr<AreaImagesQuery.MediaPagination>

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
