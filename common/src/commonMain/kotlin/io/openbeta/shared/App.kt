package io.openbeta.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.navigation.ModalBottomSheetLayout
import androidx.compose.material.navigation.rememberBottomSheetNavigator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult.ActionPerformed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.ui.common.snackbar.SnackbarManager
import io.openbeta.ui.common.systembar.SystemBarsController
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject

@Composable
fun App() {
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

    Column(modifier = Modifier.fillMaxSize()) {
      Scaffold(
        modifier = Modifier.weight(1f),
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
      Row(
        modifier = Modifier.fillMaxWidth()
          .wrapContentHeight()
          .background(MaterialTheme.colorScheme.errorContainer)
          .navigationBarsPadding(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          modifier = Modifier.padding(
            horizontal = 16.dp,
            vertical = 8.dp,
          ),
          text = "Image upload in progress...",
          style = MaterialTheme.typography.bodyLarge,
        )
        CircularProgressIndicator(
          strokeWidth = 2.dp,
          modifier = Modifier.padding(horizontal = 16.dp)
            .size(ButtonDefaults.IconSize),
            color = MaterialTheme.colorScheme.onErrorContainer,
          )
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
      val actionLabel = event.action?.let { getString(it.label) }
      val result = snackbarHostState.showSnackbar(
        message = message,
        actionLabel = actionLabel,
      )
      if (result == ActionPerformed) {
        event.action?.onActionClick()
      }
    }.launchIn(this)
}
