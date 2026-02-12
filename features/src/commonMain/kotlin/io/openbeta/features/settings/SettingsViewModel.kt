package io.openbeta.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.util.common.log.log
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.data.settings.Theme
import io.openbeta.features.settings.SettingsUiAction.BackClick
import io.openbeta.features.settings.SettingsUiAction.DynamicColorSchemeCheckChange
import io.openbeta.features.settings.SettingsUiAction.ThemeSelected
import io.openbeta.navigation.Navigator
import io.openbeta.util.common.result.onFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class SettingsViewModel(
  private val settingsRepository: SettingsRepository,
  private val navigator: Navigator,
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

  private fun onBackClicked() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onThemeSelected(theme: Theme) {
    _viewState.update {
      it.copy(
        theme = theme,
      )
    }
    viewModelScope.launch {
      settingsRepository.setTheme(theme)
        .onFailure { onSetThemeFailure() }
    }
  }

  private fun onSetThemeFailure() {
    // TODO: rollback and show snackbar
  }

  private fun onDynamicColorSchemeCheckChange(enabled: Boolean) {
    _viewState.update {
      it.copy(
        dynamicColorSchemeEnabled = enabled,
      )
    }

    viewModelScope.launch {
      settingsRepository.setDynamicColorSchemeEnabled(enabled)
        .onFailure { onEnableDynamicColorSchemeFailure() }
    }
  }

  // TODO: show snackbar
  private fun onEnableDynamicColorSchemeFailure() = _viewState.update {
    it.copy(
      dynamicColorSchemeEnabled = !it.dynamicColorSchemeEnabled,
    )
  }
}
