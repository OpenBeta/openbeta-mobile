package io.openbeta.data.testfixtures.remote

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.AreaMediaQuery
import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.data.remote.area.CachedMedia
import io.openbeta.data.remote.fragment.BulkAreaFragment
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [AreaRemoteDataSource] where areas that were not added are not found.
 */
class FakeAreaRemoteDataSource : AreaRemoteDataSource {

  private val areas = MutableStateFlow(emptyMap<String, ErrorOr<AreaQuery.Area>>())

  /**
   * Ancestor ids of every area download.
   */
  val downloads = mutableListOf<List<String>>()

  /**
   * Media returned for every cached area.
   */
  var cachedMedia = emptyList<CachedMedia>()

  /**
   * Removals from the cache as pairs of area id and media ids.
   */
  val cacheRemovals = mutableListOf<Pair<String, List<String>>>()

  /**
   * Description updates as pairs of area id and new description.
   */
  val descriptionUpdates = mutableListOf<Pair<String, String>>()

  /**
   * Location updates as pairs of area id and new location.
   */
  val locationUpdates = mutableListOf<Pair<String, String>>()

  /**
   * Result returned by every update.
   */
  var updateResult: ErrorOr<Unit> = Ok(Unit)

  /**
   * Result returned by every download.
   */
  var downloadResult: ErrorOr<List<BulkAreaFragment>> = Ok(emptyList())

  /**
   * Media returned by every media metadata download.
   */
  var media: ErrorOr<List<AreaMediaQuery.Medium>> = Ok(emptyList())

  /**
   * Ids of the areas that were refreshed.
   */
  val refreshes = mutableListOf<String>()

  /**
   * Sets the [result] returned for the area with the given [id].
   */
  fun setArea(
    id: String,
    result: ErrorOr<AreaQuery.Area>,
  ) {
    areas.value += id to result
  }

  override fun getArea(id: String): Flow<ErrorOr<AreaQuery.Area>> = areas.map { areas ->
    areas[id] ?: Err(Error.HttpError.NotFoundError)
  }

  override suspend fun refreshArea(id: String): ErrorOr<Unit> {
    refreshes += id
    return Ok(Unit)
  }

  override suspend fun downloadArea(ancestors: List<String>): ErrorOr<List<BulkAreaFragment>> {
    downloads += ancestors
    return downloadResult
  }

  override suspend fun downloadAreaMediaMetadata(
    ancestors: List<String>,
    areaId: String,
  ): ErrorOr<List<AreaMediaQuery.Medium>> = media

  override suspend fun getCachedAreaMedia(id: String) = cachedMedia

  override suspend fun removeCachedArea(
    id: String,
    mediaIds: List<String>,
  ) {
    cacheRemovals += id to mediaIds
  }

  override suspend fun updateAreaDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit> {
    descriptionUpdates += id to description
    return updateResult
  }

  override suspend fun updateAreaLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit> {
    locationUpdates += id to location
    return updateResult
  }
}
