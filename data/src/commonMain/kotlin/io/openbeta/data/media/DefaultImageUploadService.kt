package io.openbeta.data.media

import io.ktor.utils.io.ByteReadChannel
import io.openbeta.data.remote.media.MediaRemoteDataSource
import io.openbeta.data.remote.media.SignedUrlService
import io.openbeta.data.user.UserRepository
import io.openbeta.util.common.error.Error.HttpError.ForbiddenError
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.flatMap
import kotlinx.coroutines.withContext
import kotlinx.io.RawSource
import kotlinx.io.buffered
import kotlin.coroutines.CoroutineContext

internal class DefaultImageUploadService(
  private val signedUrlService: SignedUrlService,
  private val mediaRemoteDataSource: MediaRemoteDataSource,
  private val userRepository: UserRepository,
  private val coroutineContext: CoroutineContext,
) : ImageUploadService {

  override suspend fun uploadImage(
    source: RawSource,
    entityId: String,
    entityType: MediaEntityType,
  ) = withContext(coroutineContext) {
    val userId = userRepository.currentlyLoggedInUser.value?.id ?: return@withContext Result.failure(ForbiddenError)

    signedUrlService.getSignedUrl()
      .flatMap { response ->
        uploadFile(
          signedUrl = response.url,
          source = source,
        ).flatMap {
          addImage(
            userId = userId,
            url = response.fullFileName,
            entityId = entityId,
            entityType = entityType,
          )
        }
      }
  }

  private suspend fun uploadFile(
    signedUrl: String,
    source: RawSource,
  ) = source.buffered().use { bufferedSource ->
    val channel = ByteReadChannel(bufferedSource)

    signedUrlService.uploadFile(
      signedUrl = signedUrl,
      body = channel,
    )
  }

  private suspend fun addImage(
    userId: String,
    url: String,
    entityId: String,
    entityType: MediaEntityType,
  ) = mediaRemoteDataSource.addImage(
    userId = userId,
    url = url,
    entityId = entityId,
    entityType = entityType.toApiValue(),
  )
}
