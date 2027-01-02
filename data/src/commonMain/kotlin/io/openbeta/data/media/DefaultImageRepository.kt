package io.openbeta.data.media

import com.github.michaelbull.result.map
import io.openbeta.data.paging.CachedList
import io.openbeta.data.paging.PageSource
import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.data.remote.area.AreaImageRemoteDataSource
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultImageRepository(
  private val areaImageRemoteDataSource: AreaImageRemoteDataSource,
  private val coroutineContext: CoroutineContext,
) : ImageRepository {

  override fun getAreaImages(areaId: String) = PageSource<String, Image>(
    cachedList = areaImageRemoteDataSource.watchCachedImages(areaId)
      .map { images -> images.toCachedList(areaId) }
      .flowOn(coroutineContext),
    loadPage = { after ->
      withContext(coroutineContext) {
        areaImageRemoteDataSource.loadImages(
          areaId = areaId,
          after = after,
        ).map { images -> images.toCachedList(areaId) }
      }
    },
  )

  private fun AreaImagesQuery.MediaPagination.toCachedList(areaId: String) = CachedList(
    items = mediaConnection.edges
      .mapNotNull { edge -> edge.node?.mediaFragment?.toDomainModel(targetId = areaId) }
      .distinctBy { image -> image.id },
    nextKey = mediaConnection.edges.lastOrNull()?.cursor.takeIf { mediaConnection.pageInfo.hasNextPage },
  )
}
