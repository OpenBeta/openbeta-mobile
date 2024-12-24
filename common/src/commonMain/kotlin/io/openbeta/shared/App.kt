package io.openbeta.shared

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.navigation.ModalBottomSheetLayout
import androidx.compose.material.navigation.rememberBottomSheetNavigator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.ui.common.snackbar.SnackbarManager
import io.openbeta.ui.common.systembar.SystemBarsController
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.KoinContext
import org.koin.compose.koinInject

@Composable
fun App() = KoinContext {
  val settingsRepository = koinInject<SettingsRepository>()
  val systemBarsController = koinInject<SystemBarsController>()
  val theme by settingsRepository.theme.collectAsState()
  val dynamicColorSchemeEnabled by settingsRepository.dynamicColorSchemeEnabled.collectAsState()

  LaunchedEffect(theme) {
    systemBarsController.setIconColor(theme)
  }

  OpenBetaTheme(
    theme = theme,
    dynamicColorSchemeEnabled = dynamicColorSchemeEnabled,
  ) {
    val snackbarHostState = remember { SnackbarHostState() }
    ObserveSnackbarEvents(snackbarHostState = snackbarHostState)

    Scaffold(
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) {
      val bottomSheetNavigator = rememberBottomSheetNavigator()
      val navController = rememberNavController(bottomSheetNavigator)
      ModalBottomSheetLayout(
        bottomSheetNavigator = bottomSheetNavigator,
        sheetShape = RoundedCornerShape(
          topStart = 24.dp,
          topEnd = 24.dp,
        ),
      ) {
        MainNavGraph(navController = navController)
      }
    }
  }
}

@Composable
private fun ObserveSnackbarEvents(
  snackbarHostState: SnackbarHostState,
  snackbarManager: SnackbarManager = koinInject<SnackbarManager>(),
) = LaunchedEffect("snackbar") {
  snackbarManager.snackbarEvents
    .onEach { event ->
      val message = getString(event.stringResource)
      snackbarHostState.showSnackbar(message)
    }.launchIn(this)
}
