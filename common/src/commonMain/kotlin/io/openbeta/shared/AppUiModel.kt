package io.openbeta.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.area.AreaDownloadService
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.location.LocationService
import io.openbeta.notification.banner.BannerState
import io.openbeta.notification.banner.BannerType
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import openbeta.common.generated.resources.Res
import openbeta.common.generated.resources.area_download_failed_message
import openbeta.common.generated.resources.area_download_success_message
import openbeta.common.generated.resources.area_downloading_message
import openbeta.common.generated.resources.image_upload_failed_message
import openbeta.common.generated.resources.image_upload_success_message
import openbeta.common.generated.resources.image_uploading_message
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

internal class AppUiModel(
  private val settingsRepository: SettingsRepository,
  private val mapSettingsRepository: MapSettingsRepository,
  private val locationService: LocationService,
  private val snackbarManager: SnackbarManager,
  private val imageUploadService: ImageUploadService,
  private val areaDownloadService: AreaDownloadService,
) : UiModel<AppUiState> {

  @Composable
  override fun produceState(): AppUiState {
    val theme by settingsRepository.theme.collectAsStateWithLifecycle()
    val dynamicColorSchemeEnabled by settingsRepository.dynamicColorSchemeEnabled.collectAsStateWithLifecycle()
    val satelliteEnabled by mapSettingsRepository.satelliteEnabled.collectAsStateWithLifecycle()
    val deviceLocation by locationService.deviceLocation.collectAsStateWithLifecycle(initialValue = null)
    val imageUploadInProgress by imageUploadService.uploadInProgress.collectAsStateWithLifecycle()
    val areaDownloadInProgress by areaDownloadService.downloadInProgress.collectAsStateWithLifecycle()

    LaunchedEffect(imageUploadService) {
      imageUploadService.uploadResults.collect { result ->
        val message = if (result.isOk) {
          Res.string.image_upload_success_message
        } else {
          Res.string.image_upload_failed_message
        }
        snackbarManager.showSnackbar(getString(message))
      }
    }

    LaunchedEffect(areaDownloadService) {
      areaDownloadService.downloadResults.collect { result ->
        val message = if (result.isOk) {
          Res.string.area_download_success_message
        } else {
          Res.string.area_download_failed_message
        }
        snackbarManager.showSnackbar(getString(message))
      }
    }

    return AppUiState(
      theme = theme,
      dynamicColorSchemeEnabled = dynamicColorSchemeEnabled,
      satelliteEnabled = satelliteEnabled,
      deviceLocation = deviceLocation,
      bannerState = when {
        imageUploadInProgress -> BannerState.Visible(
          message = stringResource(Res.string.image_uploading_message),
          type = BannerType.Info,
          showProgress = true,
        )
        areaDownloadInProgress -> BannerState.Visible(
          message = stringResource(Res.string.area_downloading_message),
          type = BannerType.Info,
          showProgress = true,
        )
        else -> BannerState.Hidden
      },
    )
  }
}
