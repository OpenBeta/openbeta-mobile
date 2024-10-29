package io.openbeta.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.data.settings.Theme
import io.openbeta.navigation.Navigator
import io.openbeta.util.common.result.onFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class SettingsViewModel(
  private val settingsRepository: SettingsRepository,
  private val navigator: Navigator,
) : ViewModel(), SettingsActionHandler {

  private val _viewState = MutableStateFlow(
    SettingsViewState(
      theme = settingsRepository.theme.value,
      dynamicColorSchemeEnabled = settingsRepository.dynamicColorSchemeEnabled.value,
    ),
  )
  val viewState = _viewState.asStateFlow()

  override fun onBackClicked() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  override fun onThemeSelected(theme: Theme) {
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

  override fun onDynamicColorSchemeCheckChange(enabled: Boolean) {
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
