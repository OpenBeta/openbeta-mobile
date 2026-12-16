package io.openbeta.data.climb

import com.github.michaelbull.result.map
import io.openbeta.data.media.IMAGE_PAGE_SIZE
import io.openbeta.data.media.ImagePageSource
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.media.imagePage
import io.openbeta.data.media.imagesTaggedWith
import io.openbeta.data.remote.climb.ClimbImageRemoteDataSource
import io.openbeta.data.remote.climb.ClimbRemoteDataSource
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlin.coroutines.CoroutineContext

internal class DefaultClimbRepository(
  private val remoteDataSource: ClimbRemoteDataSource,
  private val imageRemoteDataSource: ClimbImageRemoteDataSource,
  private val imageUploadService: ImageUploadService,
  private val coroutineContext: CoroutineContext,
) : ClimbRepository {

  override fun getClimb(id: String) = remoteDataSource.getClimb(id)
    .map { result -> result.map { it.climbFragment.toDomainModel() } }
    .flowOn(coroutineContext)

  override fun getImages(climbId: String) = ImagePageSource(
    createdItems = imageUploadService.uploadResults.imagesTaggedWith(climbId),
    coroutineContext = coroutineContext,
  ) { after ->
    imageRemoteDataSource.getImages(
      climbId = climbId,
      after = after,
      numberPerPage = IMAGE_PAGE_SIZE,
    ).map { images ->
      val mediaConnection = images.mediaConnection
      imagePage(
        images = mediaConnection.edges.map { edge -> edge.node?.mediaFragment },
        lastCursor = mediaConnection.edges.lastOrNull()?.cursor,
        hasNextPage = mediaConnection.pageInfo.hasNextPage,
        targetId = climbId,
      )
    }
  }

  override suspend fun updateClimbDescription(
    id: String,
    description: String,
  ) = remoteDataSource.updateClimbDescription(
    id = id,
    description = description,
  )

  override suspend fun updateClimbLocation(
    id: String,
    location: String,
  ) = remoteDataSource.updateClimbLocation(
    id = id,
    location = location,
  )

  override suspend fun updateClimbProtection(
    id: String,
    protection: String,
  ) = remoteDataSource.updateClimbProtection(
    id = id,
    protection = protection,
  )
}
