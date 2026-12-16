package io.openbeta.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.location.LocationService
import io.openbeta.notification.banner.BannerManager
import io.openbeta.ui.common.uimodel.UiModel

internal class AppUiModel(
  private val settingsRepository: SettingsRepository,
  private val mapSettingsRepository: MapSettingsRepository,
  private val locationService: LocationService,
  private val bannerManager: BannerManager,
) : UiModel<AppUiState> {

  @Composable
  override fun produceState(): AppUiState {
    val theme by settingsRepository.theme.collectAsStateWithLifecycle()
    val dynamicColorSchemeEnabled by settingsRepository.dynamicColorSchemeEnabled.collectAsStateWithLifecycle()
    val satelliteEnabled by mapSettingsRepository.satelliteEnabled.collectAsStateWithLifecycle()
    val deviceLocation by locationService.deviceLocation.collectAsStateWithLifecycle(initialValue = null)
    val bannerState by bannerManager.bannerState.collectAsStateWithLifecycle()

    return AppUiState(
      theme = theme,
      dynamicColorSchemeEnabled = dynamicColorSchemeEnabled,
      satelliteEnabled = satelliteEnabled,
      deviceLocation = deviceLocation,
      bannerState = bannerState,
    )
  }
}
