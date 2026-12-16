package io.openbeta.data.media

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.map
import io.ktor.utils.io.ByteReadChannel
import io.openbeta.data.remote.media.MediaRemoteDataSource
import io.openbeta.data.remote.media.SignedUrlService
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.io.RawSource
import kotlinx.io.buffered
import kotlin.coroutines.CoroutineContext

internal class DefaultImageUploadService(
  private val signedUrlService: SignedUrlService,
  private val mediaRemoteDataSource: MediaRemoteDataSource,
  private val userRepository: UserRepository,
  coroutineContext: CoroutineContext,
) : ImageUploadService {

  private val coroutineScope = CoroutineScope(SupervisorJob() + coroutineContext)
  private val uploadCount = MutableStateFlow(0)
  private val currentlyLoggedInUser: User?
    get() = userRepository.currentlyLoggedInUser.value

  override val uploadInProgress = uploadCount
    .map { count -> count > 0 }
    .stateIn(
      scope = coroutineScope,
      started = SharingStarted.Eagerly,
      initialValue = false,
    )

  override val uploadResults = MutableSharedFlow<ErrorOr<Image>>()

  override fun uploadImage(
    source: RawSource,
    entityId: String,
    entityType: MediaEntityType,
  ) {
    uploadCount.update { count -> count + 1 }

    coroutineScope.launch {
      val result = upload(
        source = source,
        entityId = entityId,
        entityType = entityType,
      )
      uploadCount.update { count -> count - 1 }
      uploadResults.emit(result)
    }
  }

  private suspend fun upload(
    source: RawSource,
    entityId: String,
    entityType: MediaEntityType,
  ): ErrorOr<Image> {
    val userId = currentlyLoggedInUser?.id ?: return Err(Error.HttpError.ForbiddenError)

    return signedUrlService.getSignedUrl()
      .andThen { response ->
        uploadFile(
          signedUrl = response.url,
          source = source,
        ).andThen {
          addImage(
            userId = userId,
            url = response.fullFileName,
            entityId = entityId,
            entityType = entityType,
          )
        }
      }
      .map { image -> image.toDomainModel() }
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
