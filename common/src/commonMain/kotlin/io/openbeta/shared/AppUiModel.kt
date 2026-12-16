package io.openbeta.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.location.LocationService
import io.openbeta.notification.banner.BannerManager
import io.openbeta.notification.banner.BannerState
import io.openbeta.notification.banner.BannerType
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import openbeta.common.generated.resources.Res
import openbeta.common.generated.resources.image_upload_failed_message
import openbeta.common.generated.resources.image_upload_success_message
import openbeta.common.generated.resources.image_uploading_message
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

internal class AppUiModel(
  private val settingsRepository: SettingsRepository,
  private val mapSettingsRepository: MapSettingsRepository,
  private val locationService: LocationService,
  private val bannerManager: BannerManager,
  private val snackbarManager: SnackbarManager,
  private val imageUploadService: ImageUploadService,
) : UiModel<AppUiState> {

  @Composable
  override fun produceState(): AppUiState {
    val theme by settingsRepository.theme.collectAsStateWithLifecycle()
    val dynamicColorSchemeEnabled by settingsRepository.dynamicColorSchemeEnabled.collectAsStateWithLifecycle()
    val satelliteEnabled by mapSettingsRepository.satelliteEnabled.collectAsStateWithLifecycle()
    val deviceLocation by locationService.deviceLocation.collectAsStateWithLifecycle(initialValue = null)
    val bannerState by bannerManager.bannerState.collectAsStateWithLifecycle()
    val isUploadingImage by imageUploadService.isUploading.collectAsStateWithLifecycle()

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

    return AppUiState(
      theme = theme,
      dynamicColorSchemeEnabled = dynamicColorSchemeEnabled,
      satelliteEnabled = satelliteEnabled,
      deviceLocation = deviceLocation,
      bannerState = if (isUploadingImage) {
        BannerState.Visible(
          message = stringResource(Res.string.image_uploading_message),
          type = BannerType.Info,
          showProgress = true,
        )
      } else {
        bannerState
      },
    )
  }
}
