package io.openbeta.data.area

import com.github.michaelbull.result.map
import io.openbeta.data.media.ImagePage
import io.openbeta.data.media.ImagePagingSource
import io.openbeta.data.media.toDomainModel
import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.data.remote.area.AreaImageRemoteDataSource
import io.openbeta.data.remote.media.IMAGE_PAGE_SIZE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.map
import kotlin.coroutines.CoroutineContext

internal class DefaultAreaImagePagingSourceFactory(
  private val areaImageRemoteDataSource: AreaImageRemoteDataSource,
  coroutineContext: CoroutineContext,
) : AreaImagePagingSourceFactory {

  private val coroutineScope = CoroutineScope(SupervisorJob() + coroutineContext)

  override fun createPagingSource(areaId: String) = ImagePagingSource(coroutineScope) { after ->
    areaImageRemoteDataSource.getImages(
      areaId = areaId,
      after = after,
      numberPerPage = IMAGE_PAGE_SIZE,
    ).map { result -> result.map { images -> images.toImagePage(areaId) } }
  }

  private fun AreaImagesQuery.MediaPagination.toImagePage(areaId: String) = ImagePage(
    images = mediaConnection.edges.mapNotNull { edge ->
      edge.node?.mediaFragment?.toDomainModel(targetId = areaId)
    },
    nextCursor = mediaConnection.edges.lastOrNull()?.cursor.takeIf { mediaConnection.pageInfo.hasNextPage },
  )
}
