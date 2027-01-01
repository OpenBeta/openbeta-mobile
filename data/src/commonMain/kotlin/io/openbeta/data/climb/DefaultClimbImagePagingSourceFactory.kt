package io.openbeta.data.climb

import com.github.michaelbull.result.map
import io.openbeta.data.media.ImagePage
import io.openbeta.data.media.ImagePagingSource
import io.openbeta.data.media.toDomainModel
import io.openbeta.data.remote.ClimbImagesQuery
import io.openbeta.data.remote.climb.ClimbImageRemoteDataSource
import io.openbeta.data.remote.media.IMAGE_PAGE_SIZE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.map
import kotlin.coroutines.CoroutineContext

internal class DefaultClimbImagePagingSourceFactory(
  private val climbImageRemoteDataSource: ClimbImageRemoteDataSource,
  coroutineContext: CoroutineContext,
) : ClimbImagePagingSourceFactory {

  private val coroutineScope = CoroutineScope(SupervisorJob() + coroutineContext)

  override fun createPagingSource(climbId: String) = ImagePagingSource(coroutineScope) { after ->
    climbImageRemoteDataSource.getImages(
      climbId = climbId,
      after = after,
      numberPerPage = IMAGE_PAGE_SIZE,
    ).map { result -> result.map { images -> images.toImagePage(climbId) } }
  }

  private fun ClimbImagesQuery.MediaPagination.toImagePage(climbId: String) = ImagePage(
    images = mediaConnection.edges.mapNotNull { edge ->
      edge.node?.mediaFragment?.toDomainModel(targetId = climbId)
    },
    nextCursor = mediaConnection.edges.lastOrNull()?.cursor.takeIf { mediaConnection.pageInfo.hasNextPage },
  )
}
