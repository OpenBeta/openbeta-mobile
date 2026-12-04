package io.openbeta.data.media

import io.ktor.utils.io.ByteReadChannel
import io.openbeta.data.remote.media.MediaRemoteDataSource
import io.openbeta.data.remote.media.SignedUrlService
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.notification.banner.BannerManager
import io.openbeta.notification.banner.BannerType
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.result.flatMap
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.io.RawSource
import kotlinx.io.buffered
import openbeta.data.generated.resources.Res
import openbeta.data.generated.resources.image_upload_failed_message
import openbeta.data.generated.resources.image_upload_success_message
import openbeta.data.generated.resources.image_uploading_message
import org.jetbrains.compose.resources.getString
import kotlin.coroutines.CoroutineContext

internal class DefaultImageUploadService(
  private val signedUrlService: SignedUrlService,
  private val mediaRemoteDataSource: MediaRemoteDataSource,
  private val userRepository: UserRepository,
  private val bannerManager: BannerManager,
  private val snackbarManager: SnackbarManager,
  coroutineContext: CoroutineContext,
) : ImageUploadService {

  private val coroutineScope = CoroutineScope(SupervisorJob() + coroutineContext)
  private val currentlyLoggedInUser: User?
    get() = userRepository.currentlyLoggedInUser.value

  override suspend fun uploadImage(
    source: RawSource,
    entityId: String,
    entityType: MediaEntityType,
  ) {
    showUploadBanner()

    coroutineScope.launch {
      val userId = currentlyLoggedInUser?.id ?: run {
        showUploadFailedSnackbar()
        hideUploadBanner()
        return@launch
      }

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
        .onSuccess { showUploadSuccessSnackbar() }
        .onFailure { showUploadFailedSnackbar() }

      hideUploadBanner()
    }
  }

  private suspend fun showUploadBanner() = bannerManager.showBanner(
    message = getString(Res.string.image_uploading_message),
    type = BannerType.Info,
    showProgress = true,
  )

  private fun hideUploadBanner() = bannerManager.hideBanner()

  private suspend fun showUploadSuccessSnackbar() =
    snackbarManager.showSnackbar(getString(Res.string.image_upload_success_message))

  private suspend fun showUploadFailedSnackbar() =
    snackbarManager.showSnackbar(getString(Res.string.image_upload_failed_message))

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
