package io.openbeta.data.area

import io.openbeta.data.media.MEDIA_BASE_URL
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.data.remote.media.ImageDownloadService
import io.openbeta.notification.banner.BannerManager
import io.openbeta.notification.banner.BannerType
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.flatMap
import io.openbeta.util.common.result.map
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import openbeta.data.generated.resources.Res
import openbeta.data.generated.resources.area_download_failed_message
import openbeta.data.generated.resources.area_download_success_message
import openbeta.data.generated.resources.area_downloading_message
import org.jetbrains.compose.resources.getString
import kotlin.coroutines.CoroutineContext

internal class DefaultAreaDownloadService(
  private val areaRemoteDataSource: AreaRemoteDataSource,
  private val imageDownloadService: ImageDownloadService,
  private val bannerManager: BannerManager,
  private val snackbarManager: SnackbarManager,
  coroutineContext: CoroutineContext,
) : AreaDownloadService {

  private val coroutineScope = CoroutineScope(SupervisorJob() + coroutineContext)

  override suspend fun downloadArea(
    ancestors: List<String>,
    areaId: String,
    includeImages: Boolean,
  ) {
    showDownloadBanner()

    coroutineScope.launch {
      areaRemoteDataSource.downloadArea(ancestors)
        .flatMap {
          if (includeImages) {
            downloadImages(
              ancestors = ancestors,
              areaId = areaId,
            )
          } else {
            Result.success(Unit)
          }
        }
        .onFailure { showDownloadFailedSnackbar() }
        .onSuccess { showDownloadSuccessSnackbar() }

      hideDownloadBanner()
    }
  }

  private suspend fun downloadImages(
    ancestors: List<String>,
    areaId: String,
  ) = areaRemoteDataSource.downloadAreaMediaMetadata(
    ancestors = ancestors,
    areaId = areaId,
  ).map { mediaList ->
    val urls = mediaList.map { media -> "$MEDIA_BASE_URL${media.mediaFragment.mediaUrl}" }
    imageDownloadService.download(urls)
  }

  private suspend fun showDownloadBanner() = bannerManager.showBanner(
    message = getString(Res.string.area_downloading_message),
    type = BannerType.Info,
    showProgress = true,
  )

  private fun hideDownloadBanner() = bannerManager.hideBanner()

  private suspend fun showDownloadSuccessSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.area_download_success_message))
  }

  private suspend fun showDownloadFailedSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.area_download_failed_message))
  }
}
