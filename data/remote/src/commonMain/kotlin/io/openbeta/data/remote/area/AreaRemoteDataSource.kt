package io.openbeta.data.remote.area

import io.openbeta.data.remote.AreaMediaQuery
import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.fragment.BulkAreaFragment
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Remote source for fetching, downloading and editing areas.
 */
interface AreaRemoteDataSource {

  /**
   * @return a [Flow] of the area with the given [id].
   */
  fun getArea(id: String): Flow<ErrorOr<AreaQuery.Area>>

  /**
   * Fetches the area with the given [id] from the network, updating any [getArea] flows for it.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun refreshArea(id: String): ErrorOr<Unit>

  /**
   * Fetches the area at the end of [ancestors] along with all of its sub-areas and climbs so that they are
   * available offline.
   *
   * @param ancestors Ids of the areas from the root area down to the area to download.
   *
   * @return an [ErrorOr] with the area and its sub-areas.
   */
  suspend fun downloadArea(ancestors: List<String>): ErrorOr<List<BulkAreaFragment>>

  /**
   * Fetches the metadata of all images in the area with the given [areaId] and its sub-areas and climbs.
   *
   * @param ancestors Ids of the areas from the root area down to the area.
   *
   * @return an [ErrorOr] with the metadata of the images.
   */
  suspend fun downloadAreaMediaMetadata(
    ancestors: List<String>,
    areaId: String,
  ): ErrorOr<List<AreaMediaQuery.Medium>>

  /**
   * @return the cached media of the area with the given [id] and its sub-areas and climbs.
   */
  suspend fun getCachedAreaMedia(id: String): List<CachedMedia>

  /**
   * Removes the area with the given [id], its sub-areas and climbs, and the media with the given [mediaIds] from the
   * cache.
   */
  suspend fun removeCachedArea(
    id: String,
    mediaIds: List<String>,
  )

  /**
   * Sets the general description of the area with the given [id] to [description].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateAreaDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit>

  /**
   * Sets the location description of the area with the given [id] to [location].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateAreaLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit>
}
