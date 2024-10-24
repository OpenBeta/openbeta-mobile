package io.openbeta.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.ui.common.theme.OpenBetaTheme
import org.koin.compose.KoinContext
import org.koin.compose.koinInject

@Composable
fun App() = KoinContext {
  val settingsRepository = koinInject<SettingsRepository>()
  val theme by settingsRepository.theme.collectAsState()
  val dynamicColorSchemeEnabled by settingsRepository.dynamicColorSchemeEnabled.collectAsState()

  OpenBetaTheme(
    theme = theme,
    dynamicColorSchemeEnabled = dynamicColorSchemeEnabled,
  ) {
    MainNavGraph()
  }
}
