package io.openbeta.shared

import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import io.openbeta.features.home.HomeScreen
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.navigation.BottomSheet
import io.openbeta.navigation.BottomSheetSceneStrategy
import io.openbeta.navigation.Dialog
import io.openbeta.navigation.NavDestination
import io.openbeta.navigation.Navigator
import io.openbeta.navigation.Screen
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
  val destinationMetadata = remember(destinations) {
    destinations.associate { it.navKeyClass to it.metadata }
  }
  val savedStateConfiguration = remember(destinations) {
    SavedStateConfiguration {
      serializersModule = navKeySerializersModule(destinations)
    }
  }
  val backStack = rememberNavBackStack(savedStateConfiguration, HomeScreen)

  val currentNavKey = backStack.lastOrNull()
  val isSystemInDarkTheme = isSystemInDarkTheme()
  LaunchedEffect(currentNavKey, isSystemInDarkTheme) {
    if (currentNavKey is ImageViewerScreen) {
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
      navEntry(
        navKey = navKey,
        destinationMetadata = destinationMetadata[navKey::class].orEmpty(),
      )
    },
  )

  LaunchedEffect(navigator, backStack) {
    navigator.navEvents.collect(backStack::navigate)
  }
}

private fun navEntry(
  navKey: NavKey,
  destinationMetadata: Map<String, Any>,
): NavEntry<NavKey> {
  val metadata = navKeyMetadata(navKey) + destinationMetadata
  return when (navKey) {
    is Screen -> NavEntry(key = navKey, metadata = metadata) { navKey.Content() }
    is Dialog -> NavEntry(
      key = navKey,
      metadata = metadata + DialogSceneStrategy.dialog(),
    ) { navKey.Content() }

    is BottomSheet -> NavEntry(
      key = navKey,
      metadata = metadata + BottomSheetSceneStrategy.bottomSheet(),
    ) { navKey.Content() }

    else -> error("Unknown nav key: $navKey")
  }
}
