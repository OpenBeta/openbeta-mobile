package io.openbeta.ui.common.systembar

import io.openbeta.data.settings.SettingsRepository
import io.openbeta.data.settings.Theme
import io.openbeta.util.common.log.log
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class SystemBarsController(
  private val settingsRepository: SettingsRepository,
) {

  private val _events = Channel<SystemBarEvent>(capacity = 1)
  val events = _events.receiveAsFlow()

  fun setLightIcons() {
    log.i { "Setting light system bars icon color" }

    _events.trySend(SystemBarEvent.SetLightIcons)
  }

  fun setDarkIcons() {
    log.i { "Setting dark system bars icon color" }

    _events.trySend(SystemBarEvent.SetDarkIcons)
  }

  fun setIconColor(theme: Theme) {
    log.i { "Setting system bars icon color for theme $theme" }

    _events.trySend(SystemBarEvent.SetIconColorForTheme(theme))
  }

  fun resetIconColor(): Unit = setIconColor(settingsRepository.theme.value)
}

sealed interface SystemBarEvent {
  data object SetLightIcons : SystemBarEvent

  data object SetDarkIcons : SystemBarEvent

  data class SetIconColorForTheme(
    val theme: Theme,
  ) : SystemBarEvent
}
