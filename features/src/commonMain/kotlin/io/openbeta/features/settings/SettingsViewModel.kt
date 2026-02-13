package io.openbeta.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.data.settings.Theme
import io.openbeta.features.settings.SettingsUiAction.BackClick
import io.openbeta.features.settings.SettingsUiAction.DynamicColorSchemeCheckChange
import io.openbeta.features.settings.SettingsUiAction.ThemeSelected
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.onFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.getString

internal class SettingsViewModel(
  private val settingsRepository: SettingsRepository,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel() {

  private val _viewState = MutableStateFlow(
    SettingsViewState(
      theme = settingsRepository.theme.value,
      dynamicColorSchemeEnabled = settingsRepository.dynamicColorSchemeEnabled.value,
    ),
  )
  val viewState = _viewState.asStateFlow()

  fun onUiAction(action: SettingsUiAction) {
    log.i { "Ui Action: $action" }

    when (action) {
      BackClick -> onBackClicked()
      is ThemeSelected -> onThemeSelected(action.theme)
      is DynamicColorSchemeCheckChange -> onDynamicColorSchemeCheckChange(action.enabled)
    }
  }

  private fun onBackClicked() = viewModelScope.launch { navigator.popBackStack() }

  private fun onThemeSelected(theme: Theme) {
    _viewState.update {
      it.copy(theme = theme)
    }
    viewModelScope.launch {
      settingsRepository.setTheme(theme)
        .onFailure { onSetThemeFailure() }
    }
  }

  private fun onSetThemeFailure() {
    log.e { "Failed to save theme" }

    showErrorSnackbar()
  }

  private fun onDynamicColorSchemeCheckChange(enabled: Boolean) {
    _viewState.update {
      it.copy(dynamicColorSchemeEnabled = enabled)
    }

    viewModelScope.launch {
      settingsRepository.setDynamicColorSchemeEnabled(enabled)
        .onFailure { onToggleDynamicColorSchemeFailure() }
    }
  }

  private fun onToggleDynamicColorSchemeFailure() {
    log.e { "Failed to save dynamic color theme" }

    _viewState.update {
      it.copy(dynamicColorSchemeEnabled = !it.dynamicColorSchemeEnabled)
    }
    showErrorSnackbar()
  }

  private fun showErrorSnackbar() = viewModelScope.launch {
    snackbarManager
      .showSnackbar(getString(Res.string.common_generic_error_message))
  }
}
