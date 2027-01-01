package io.openbeta.data.remote.area

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.api.Query
import com.apollographql.cache.normalized.ApolloStore
import com.apollographql.cache.normalized.FetchPolicy.NetworkOnly
import com.apollographql.cache.normalized.api.CacheHeaders
import com.apollographql.cache.normalized.api.CacheKey
import com.apollographql.cache.normalized.api.NormalizedCache
import com.apollographql.cache.normalized.api.ReadOnlyNormalizedCache
import com.apollographql.cache.normalized.api.Record
import com.apollographql.cache.normalized.fetchPolicy
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.map
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import com.github.michaelbull.result.toResultOr
import io.openbeta.data.remote.AreaMediaQuery
import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.BulkAreaQuery
import io.openbeta.data.remote.UpdateAreaDescriptionMutation
import io.openbeta.data.remote.UpdateAreaLocationMutation
import io.openbeta.data.remote.cache.doNotWriteToDisk
import io.openbeta.data.remote.cache.watchCacheAndNetwork
import io.openbeta.data.remote.fragment.BulkAreaFragment
import io.openbeta.data.remote.toResult
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

// The API returns at most 500 areas when no limit is given, so larger areas have to be downloaded in pages.
internal const val DOWNLOAD_PAGE_SIZE = 500

private const val AREA_TYPENAME = "Area"
private const val CLIMB_TYPENAME = "Climb"
private const val PITCH_TYPENAME = "Pitch"
private const val MEDIA_TYPENAME = "MediaWithTags"
private const val ENTITY_TAG_TYPENAME = "EntityTag"

private val subtreeTypenames = listOf(
  AREA_TYPENAME,
  CLIMB_TYPENAME,
  PITCH_TYPENAME,
  ENTITY_TAG_TYPENAME,
)

@Suppress("detekt:StringLiteralDuplication")
internal class AreaApolloDataSource(
  private val apolloClient: ApolloClient,
  private val apolloStore: ApolloStore,
) : AreaRemoteDataSource {

  override fun getArea(id: String): Flow<ErrorOr<AreaQuery.Area>> {
    log.i { "Fetching area with id $id" }

    val query = AreaQuery(Optional.present(id))
    return apolloClient.query(query)
      .doNotWriteToDisk()
      .watchCacheAndNetwork()
      .map { response ->
        response.exception?.let { throw it }

        val data = response.data
        val area = requireNotNull(data?.area) {
          "No area found with id $id"
        }
        Ok(area) as ErrorOr<AreaQuery.Area>
      }
      .catch { e ->
        log.e(e) { "Error fetching area with id $id" }
        val error = e.toApiError()
        emit(Err(error))
      }
  }

  override suspend fun downloadArea(ancestors: List<String>): ErrorOr<List<BulkAreaFragment>> {
    log.i { "Downloading area with ancestors: $ancestors" }

    return downloadAllPages(
      createQuery = { offset ->
        BulkAreaQuery(
          ancestors = ancestors,
          limit = DOWNLOAD_PAGE_SIZE,
          offset = offset,
        )
      },
      getAreas = { data -> data.bulkAreas },
    ).andThen { areas ->
      if (areas.isEmpty()) {
        log.e { "No area found with ancestors $ancestors" }
        Err(Error.HttpError.NotFoundError)
      } else {
        log.i { "Successfully downloaded ${areas.size} areas with ancestors: $ancestors" }
        Ok(areas.map { area -> area.bulkAreaFragment })
      }
    }
  }

  override suspend fun downloadAreaMediaMetadata(
    ancestors: List<String>,
    areaId: String,
  ): ErrorOr<List<AreaMediaQuery.Medium>> {
    log.i { "Downloading media metadata for area $areaId" }

    return downloadAllPages(
      createQuery = { offset ->
        AreaMediaQuery(
          ancestors = ancestors,
          limit = DOWNLOAD_PAGE_SIZE,
          offset = offset,
        )
      },
      getAreas = { data -> data.bulkAreas },
    ).map { areas ->
      require(areas.isNotEmpty()) { "No area found with id $areaId" }

      log.i { "Successfully downloaded media metadata for area $areaId" }
      areas.flatMap { area -> area.mediaFilterNotNull().orEmpty() }
    }
  }

  private suspend fun <D : Query.Data, A : Any> downloadAllPages(
    createQuery: (offset: Int) -> Query<D>,
    getAreas: (D) -> List<A?>?,
  ): ErrorOr<List<A>> {
    val areas = mutableListOf<A>()
    var offset = 0
    do {
      val query = createQuery(offset)
      val response = apolloClient.query(query)
        .fetchPolicy(NetworkOnly)
        .execute()

      response.exception?.let { e ->
        log.e(e) { "Error downloading page: $query" }
        return Err(e.toApiError())
      }

      val page = getAreas(response.dataAssertNoErrors).orEmpty()
      areas += page.filterNotNull()
      offset += DOWNLOAD_PAGE_SIZE
    } while (page.size >= DOWNLOAD_PAGE_SIZE)
    return Ok(areas)
  }

  override suspend fun getCachedAreaMedia(id: String) = apolloStore.accessCache { cache ->
    val mediaKeys = cache.loadSubtree(listOf(CacheKey(AREA_TYPENAME, id)))
      .asSequence()
      .flatMap { record -> record.referencedFields() }
      .filter { cacheKey -> cacheKey.isOfType(MEDIA_TYPENAME) }
      .distinct()
      .toList()
    cache.loadRecords(
      keys = mediaKeys,
      cacheHeaders = CacheHeaders.NONE,
    ).map { record -> cache.loadMedia(record) }
  }

  override suspend fun removeCachedArea(
    id: String,
    mediaIds: List<String>,
  ) {
    log.i { "Removing area $id and ${mediaIds.size} media from cache" }

    val rootKeys = listOf(CacheKey(AREA_TYPENAME, id)) + mediaIds.map { mediaId -> CacheKey(MEDIA_TYPENAME, mediaId) }
    val cacheKeys = apolloStore.accessCache { cache ->
      val subtreeKeys = cache.loadSubtree(rootKeys).map { record -> record.key }.toSet()
      // Images become unreadable offline if the target of one of their tags is missing
      subtreeKeys - cache.loadTagTargets(ignoredTags = subtreeKeys)
    }
    apolloStore.remove(
      cacheKeys = cacheKeys.toList(),
      cascade = false,
    )
  }

  override suspend fun updateAreaDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit> {
    log.i { "Updating description for area $id" }

    val mutation = UpdateAreaDescriptionMutation(
      uuid = id,
      description = Optional.present(description),
    )

    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error updating description of area $id" } }
      .mapError { it.toApiError() }
      .andThen { data -> data.updateArea.toResultOr { Error.HttpError.NotFoundError } }
      .onOk { log.i { "Successfully updated description of area $id" } }
      .map { }
  }

  override suspend fun updateAreaLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit> {
    log.i { "Updating location for area $id" }

    val mutation = UpdateAreaLocationMutation(
      uuid = id,
      areaLocation = Optional.present(location),
    )

    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error updating location of area $id" } }
      .mapError { it.toApiError() }
      .andThen { data -> data.updateArea.toResultOr { Error.HttpError.NotFoundError } }
      .onOk { log.i { "Successfully updated location of area $id" } }
      .map { }
  }
}

private suspend fun NormalizedCache.loadSubtree(rootKeys: List<CacheKey>): List<Record> {
  val records = mutableListOf<Record>()
  val visitedKeys = rootKeys.toMutableSet()
  var pendingKeys = rootKeys
  while (pendingKeys.isNotEmpty()) {
    val pendingRecords = loadRecords(
      keys = pendingKeys,
      cacheHeaders = CacheHeaders.NONE,
    )
    records += pendingRecords
    pendingKeys = pendingRecords
      .asSequence()
      .flatMap { record -> record.referencedFields().filter { cacheKey -> cacheKey.isInSubtreeOf(record) } }
      .filter { cacheKey -> visitedKeys.add(cacheKey) }
      .toList()
  }
  return records
}

private suspend fun NormalizedCache.loadTagTargets(ignoredTags: Set<CacheKey>): Set<CacheKey> {
  val targets = mutableSetOf<CacheKey>()
  generateSequence<ReadOnlyNormalizedCache>(this) { cache -> cache.nextCache }.forEach { cache ->
    cache.loadAllRecords()
      .filter { record -> record.key.isOfType(ENTITY_TAG_TYPENAME) && record.key !in ignoredTags }
      .collect { tag -> targets += tag.referencedFields() }
  }
  return targets
}

// Tags can be for areas and climbs outside of the subtree
private fun CacheKey.isInSubtreeOf(record: Record) = when {
  key.startsWith("${record.key.key}.") -> true
  record.key.isOfType(ENTITY_TAG_TYPENAME) -> false
  else -> subtreeTypenames.any { typename -> isOfType(typename) }
}

private fun CacheKey.isOfType(typename: String) = key.startsWith("$typename:")

private suspend fun NormalizedCache.loadMedia(record: Record) = CachedMedia(
  id = record.stringField("id"),
  mediaUrl = record.stringField("mediaUrl"),
  targetIds = loadRecords(
    keys = record.referencedFields().filter { cacheKey -> cacheKey.isOfType(ENTITY_TAG_TYPENAME) },
    cacheHeaders = CacheHeaders.NONE,
  ).flatMap { tag -> tag.referencedFields() }
    .map { cacheKey -> cacheKey.key.substringAfter(':') }
    .toSet(),
)

private fun Record.stringField(name: String) = checkNotNull(fields[name] as? String) {
  "Missing $name in cache record ${key.key}"
}
