package io.openbeta.features.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.michaelbull.result.onErr
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.settings.LengthUnit
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.data.settings.Theme
import io.openbeta.features.settings.SettingsUiAction.AreaOutlineCheckChange
import io.openbeta.features.settings.SettingsUiAction.BackClick
import io.openbeta.features.settings.SettingsUiAction.DynamicColorSchemeCheckChange
import io.openbeta.features.settings.SettingsUiAction.LengthUnitSelected
import io.openbeta.features.settings.SettingsUiAction.ThemeSelected
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message

internal class SettingsUiModel(
  private val navigator: SettingsNavigator,
  private val settingsRepository: SettingsRepository,
  private val mapSettingsRepository: MapSettingsRepository,
  private val snackbarManager: SnackbarManager,
) : UiModel<SettingsUiState> {

  @Composable
  override fun produceState(): SettingsUiState {
    val scope = retainCoroutineScope()
    val theme by settingsRepository.theme.collectAsStateWithLifecycle()
    val dynamicColorSchemeEnabled by settingsRepository.dynamicColorSchemeEnabled.collectAsStateWithLifecycle()
    val lengthUnit by settingsRepository.lengthUnit.collectAsStateWithLifecycle()
    val areaOutlineEnabled by mapSettingsRepository.areaOutlineEnabled.collectAsStateWithLifecycle()

    return SettingsUiState(
      theme = theme,
      dynamicColorSchemeEnabled = dynamicColorSchemeEnabled,
      lengthUnit = lengthUnit,
      areaOutlineEnabled = areaOutlineEnabled,
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          is ThemeSelected -> scope.launch { setTheme(action.theme) }
          is DynamicColorSchemeCheckChange -> scope.launch { setDynamicColorSchemeEnabled(action.enabled) }
          is LengthUnitSelected -> scope.launch { setLengthUnit(action.lengthUnit) }
          is AreaOutlineCheckChange -> scope.launch { setAreaOutlineEnabled(action.enabled) }
        }
      },
    )
  }

  private suspend fun setTheme(theme: Theme) {
    settingsRepository.setTheme(theme)
      .onErr {
        log.e { "Failed to save theme" }
        showErrorSnackbar()
      }
  }

  private suspend fun setDynamicColorSchemeEnabled(enabled: Boolean) {
    settingsRepository.setDynamicColorSchemeEnabled(enabled)
      .onErr {
        log.e { "Failed to save dynamic color scheme" }
        showErrorSnackbar()
      }
  }

  private suspend fun setLengthUnit(lengthUnit: LengthUnit) {
    settingsRepository.setLengthUnit(lengthUnit)
      .onErr {
        log.e { "Failed to save length unit" }
        showErrorSnackbar()
      }
  }

  private suspend fun setAreaOutlineEnabled(enabled: Boolean) {
    mapSettingsRepository.setAreaOutlineEnabled(enabled)
      .onErr {
        log.e { "Failed to save area outline" }
        showErrorSnackbar()
      }
  }

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(Res.string.common_generic_error_message)
  }
}
