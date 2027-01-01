package io.openbeta.data.remote.area

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.cache.normalized.ApolloStore
import com.apollographql.cache.normalized.FetchPolicy.CacheOnly
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.watch
import io.openbeta.data.remote.AddMediaMutation.AddMediaObject
import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.data.remote.AreaImagesQuery.MediaConnection
import io.openbeta.data.remote.AreaImagesQuery.MediaPagination
import io.openbeta.data.remote.cache.memoryOnlyWriteHeaders
import io.openbeta.data.remote.media.IMAGE_PAGE_SIZE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Keeps the images loaded for each area in a single cached list. The list is the response to an [AreaImagesQuery]
 * without a cursor or page size, which is also how all images of a downloaded area are read from the cache.
 */
internal class AreaImageCache(
  private val apolloClient: ApolloClient,
  private val apolloStore: ApolloStore,
) {

  private val mutex = Mutex()

  /**
   * @return a flow of the cached images of the area with the given [areaId], which emits every time they change.
   */
  fun watchImages(areaId: String): Flow<MediaPagination> = apolloClient.query(listQuery(areaId))
    .fetchPolicy(CacheOnly)
    .watch()
    .mapNotNull { response -> response.data?.area?.mediaPagination }

  /**
   * Adds a [page] to the cached images of the area with the given [areaId].
   *
   * @param after Cursor the page was loaded after, or null if it is the first page.
   *
   * @return all cached images of the area, or null if the area does not exist.
   */
  suspend fun addPage(
    areaId: String,
    after: String?,
    page: AreaImagesQuery.Data,
  ): MediaPagination? = mutex.withLock {
    val cachedImages = read(listQuery(areaId))?.area?.mediaPagination?.mediaConnection
    val data = page.updateImages { newImages ->
      when {
        cachedImages == null -> newImages
        after == null -> cachedImages.withFirstPage(newImages)
        else -> cachedImages.withNextPage(
          page = newImages,
          after = after,
        )
      }
    }
    write(
      query = listQuery(areaId),
      data = data,
    )
    data.area?.mediaPagination
  }

  /**
   * Adds a new [image] to the front of the cached images of the area with the given [areaId], if there are any.
   */
  suspend fun addImage(
    areaId: String,
    image: AddMediaObject,
  ) = mutex.withLock {
    val edge = AreaImagesQuery.Edge(
      __typename = "MediaEdge",
      cursor = image.id,
      node = AreaImagesQuery.Node(
        __typename = image.__typename,
        id = image.id,
        mediaFragment = image.mediaFragment,
      ),
    )
    // TODO: Only update the list once the gallery and image viewer don't read the first page from the cache
    for (query in listOf(listQuery(areaId), firstPageQuery(areaId))) {
      val cachedData = read(query) ?: continue
      write(
        query = query,
        data = cachedData.updateImages { images -> images.copy(edges = listOf(edge) + images.edges) },
      )
    }
  }

  private fun listQuery(areaId: String) = AreaImagesQuery(uuid = Optional.present(areaId))

  private fun firstPageQuery(areaId: String) = AreaImagesQuery(
    uuid = Optional.present(areaId),
    numberPerPage = Optional.present(IMAGE_PAGE_SIZE),
  )

  private suspend fun read(query: AreaImagesQuery) = apolloStore.readOperation(query).data

  private suspend fun write(
    query: AreaImagesQuery,
    data: AreaImagesQuery.Data,
  ) {
    apolloStore.writeOperation(
      operation = query,
      data = data,
      cacheHeaders = memoryOnlyWriteHeaders,
      publish = true,
    )
  }

  // Keeps the images after the first page if there is no gap between them
  private fun MediaConnection.withFirstPage(page: MediaConnection): MediaConnection {
    val lastCursor = page.edges.lastOrNull()?.cursor
    val lastIndex = edges.indexOfFirst { edge -> edge.cursor == lastCursor }
    if (lastIndex == -1 || lastIndex == edges.lastIndex || !page.pageInfo.hasNextPage) return page

    return copy(edges = page.edges + edges.drop(lastIndex + 1))
  }

  private fun MediaConnection.withNextPage(
    page: MediaConnection,
    after: String,
  ): MediaConnection {
    val afterIndex = edges.indexOfFirst { edge -> edge.cursor == after }
    // The list was replaced while the page was loading
    if (afterIndex == -1) return this

    return page.copy(edges = edges.take(afterIndex + 1) + page.edges)
  }

  private fun AreaImagesQuery.Data.updateImages(update: (MediaConnection) -> MediaConnection) = copy(
    area = area?.let { area ->
      area.copy(
        mediaPagination = area.mediaPagination?.let { pagination ->
          pagination.copy(mediaConnection = update(pagination.mediaConnection))
        },
      )
    },
  )
}
