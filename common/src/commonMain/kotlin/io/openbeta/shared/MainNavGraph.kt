package io.openbeta.shared

import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import io.openbeta.features.home.HomeNavKey
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.navigation.BottomSheetSceneStrategy
import io.openbeta.navigation.NavDestination
import io.openbeta.navigation.Navigator
import io.openbeta.navigation.navKeyMetadata
import io.openbeta.navigation.navKeySerializersModule
import io.openbeta.navigation.rememberRetainedNavEntryDecorator
import io.openbeta.navigation.util.navigate
import io.openbeta.ui.common.animation.defaultFadeIn
import io.openbeta.ui.common.animation.defaultFadeOut
import io.openbeta.ui.common.systembar.SystemBarsController
import org.koin.compose.getKoin
import org.koin.compose.koinInject

@Composable
internal fun MainNavGraph(
  navigator: Navigator = koinInject(),
  systemBarsController: SystemBarsController = koinInject<SystemBarsController>(),
) {
  val koin = getKoin()
  val destinations = remember(koin) { koin.getAll<NavDestination<*>>() }
  val destinationsByNavKeyClass = remember(destinations) {
    destinations.associateBy { it.navKeyClass }
  }
  val savedStateConfiguration = remember(destinations) {
    SavedStateConfiguration {
      serializersModule = navKeySerializersModule(destinations)
    }
  }
  val backStack = rememberNavBackStack(
    savedStateConfiguration,
    HomeNavKey,
  )

  val currentNavKey = backStack.lastOrNull()
  val isSystemInDarkTheme = isSystemInDarkTheme()
  LaunchedEffect(currentNavKey, isSystemInDarkTheme) {
    if (currentNavKey is ImageViewerNavKey) {
      systemBarsController.setLightIcons()
    } else {
      systemBarsController.resetIconColor()
    }
  }

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryDecorators = listOf(
      rememberSaveableStateHolderNavEntryDecorator(),
      rememberViewModelStoreNavEntryDecorator(),
      rememberRetainedNavEntryDecorator(),
    ),
    sceneStrategies = listOf(
      DialogSceneStrategy(),
      BottomSheetSceneStrategy(),
    ),
    transitionSpec = { defaultFadeIn() togetherWith defaultFadeOut() },
    popTransitionSpec = { defaultFadeIn() togetherWith defaultFadeOut() },
    predictivePopTransitionSpec = { defaultFadeIn() togetherWith defaultFadeOut() },
    entryProvider = { navKey ->
      val destination = requireNotNull(destinationsByNavKeyClass[navKey::class]) { "No destination for $navKey" }
      NavEntry(key = navKey, metadata = navKeyMetadata(navKey) + destination.metadata) {
        destination.Content(navKey = navKey, backStack = backStack)
      }
    },
  )

  LaunchedEffect(navigator, backStack) {
    navigator.navEvents.collect(backStack::navigate)
  }
}
