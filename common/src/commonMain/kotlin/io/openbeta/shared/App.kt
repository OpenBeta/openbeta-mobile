@file:Suppress("UsingMaterialAndMaterial3Libraries", "ComposableTargetInference")

package io.openbeta.shared

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.navigation.ModalBottomSheetLayout
import androidx.compose.material.navigation.rememberBottomSheetNavigator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult.ActionPerformed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.features.map.LocalCragMapState
import io.openbeta.features.map.rememberCragMapState
import io.openbeta.location.LocationService
import io.openbeta.notification.banner.BannerManager
import io.openbeta.notification.banner.BannerState
import io.openbeta.notification.banner.BannerType
import io.openbeta.notification.banner.BannerType.Error
import io.openbeta.notification.banner.BannerType.Info
import io.openbeta.notification.banner.BannerType.Warning
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.systembar.SystemBarsController
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.compose.koinInject

/**
 * Root composable of the app.
 */
@Suppress("ComposeModifierMissing", "UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun App() {
  val imageLoader = koinInject<ImageLoader>()
  val settingsRepository = koinInject<SettingsRepository>()
  val systemBarsController = koinInject<SystemBarsController>()
  val bannerManager = koinInject<BannerManager>()
  val theme by settingsRepository.theme.collectAsState()
  val dynamicColorSchemeEnabled by settingsRepository.dynamicColorSchemeEnabled.collectAsState()
  val bannerState by bannerManager.bannerState.collectAsState()
  val mapSettingsRepository = koinInject<MapSettingsRepository>()
  val locationService = koinInject<LocationService>()

  val satelliteEnabled by mapSettingsRepository.satelliteEnabled.collectAsState()
  val deviceLocation by locationService.deviceLocation.collectAsState(null)

  val cragMapState = rememberCragMapState(
    satelliteEnabled = satelliteEnabled,
    deviceLocation = deviceLocation,
  )

  setSingletonImageLoaderFactory { imageLoader }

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
          CompositionLocalProvider(LocalCragMapState provides cragMapState) {
            MainNavGraph(navController = navController)
          }
        }
      }

      AnimatedVisibility(
        visible = bannerState is BannerState.Visible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
      ) {
        if (bannerState is BannerState.Visible) {
          Banner(bannerState = bannerState as BannerState.Visible)
        }
      }
    }
  }
}

@Composable
private fun Banner(bannerState: BannerState.Visible) = Row(
  modifier = Modifier
    .fillMaxWidth()
    .wrapContentHeight()
    .background(bannerState.type.backgroundColor)
    .navigationBarsPadding(),
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = Arrangement.SpaceBetween,
) {
  Text(
    modifier = Modifier.padding(
      horizontal = 16.dp,
      vertical = 8.dp,
    ),
    text = bannerState.message,
    style = MaterialTheme.typography.bodyLarge,
    color = bannerState.type.contentColor,
  )

  if (bannerState.showProgress) {
    CircularProgressIndicator(
      strokeWidth = 2.dp,
      modifier = Modifier
        .padding(horizontal = 16.dp)
        .size(ButtonDefaults.IconSize),
      color = bannerState.type.contentColor,
    )
  }
}

private val BannerType.backgroundColor
  @Composable
  @ReadOnlyComposable
  get() = when (this) {
    Info -> MaterialTheme.colorScheme.primaryContainer
    Warning -> MaterialTheme.colorScheme.tertiaryContainer
    Error -> MaterialTheme.colorScheme.errorContainer
  }

private val BannerType.contentColor
  @ReadOnlyComposable
  @Composable
  get() = when (this) {
    Info -> MaterialTheme.colorScheme.onPrimaryContainer
    Warning -> MaterialTheme.colorScheme.onTertiaryContainer
    Error -> MaterialTheme.colorScheme.onErrorContainer
  }

@Composable
private fun ObserveSnackbarEvents(
  snackbarHostState: SnackbarHostState,
  snackbarManager: SnackbarManager = koinInject<SnackbarManager>(),
) = LaunchedEffect("snackbar") {
  snackbarManager.snackbarEvents
    .onEach { event ->
      val result = snackbarHostState.showSnackbar(
        message = event.message,
        actionLabel = event.action?.label,
        duration = SnackbarDuration.Short,
      )
      if (result == ActionPerformed) {
        event.action?.onActionClick()
      }
    }
    .launchIn(this)
}
