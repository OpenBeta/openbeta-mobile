package io.openbeta.data.area

import com.github.michaelbull.result.map
import io.openbeta.data.media.IMAGE_PAGE_SIZE
import io.openbeta.data.media.ImagePageSource
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.media.imagePage
import io.openbeta.data.media.imagesTaggedWith
import io.openbeta.data.remote.area.AreaImageRemoteDataSource
import io.openbeta.data.remote.area.AreaRemoteDataSource
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultAreaRepository(
  private val remoteDataSource: AreaRemoteDataSource,
  private val imageRemoteDataSource: AreaImageRemoteDataSource,
  private val imageUploadService: ImageUploadService,
  private val coroutineContext: CoroutineContext,
) : AreaRepository {

  override fun getArea(id: String) = remoteDataSource.getArea(id)
    .map { result -> result.map { it.toDomainModel() } }
    .flowOn(coroutineContext)

  override fun getImages(areaId: String) = ImagePageSource(
    createdItems = imageUploadService.uploadResults.imagesTaggedWith(areaId),
    coroutineContext = coroutineContext,
  ) { after ->
    imageRemoteDataSource.getImages(
      areaId = areaId,
      after = after,
      numberPerPage = IMAGE_PAGE_SIZE,
    ).map { images ->
      val mediaConnection = images.mediaConnection
      imagePage(
        images = mediaConnection.edges.map { edge -> edge.node?.mediaFragment },
        lastCursor = mediaConnection.edges.lastOrNull()?.cursor,
        hasNextPage = mediaConnection.pageInfo.hasNextPage,
        targetId = areaId,
      )
    }
  }

  override suspend fun updateAreaDescription(
    id: String,
    description: String,
  ) = withContext(coroutineContext) {
    remoteDataSource.updateAreaDescription(
      id = id,
      description = description,
    )
  }

  override suspend fun updateAreaLocation(
    id: String,
    location: String,
  ) = withContext(coroutineContext) {
    remoteDataSource.updateAreaLocation(
      id = id,
      location = location,
    )
  }
}
