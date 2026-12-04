package io.openbeta.shared

import androidx.compose.material.navigation.bottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.dialog
import androidx.navigation.toRoute
import co.touchlab.kermit.Logger
import io.openbeta.features.about.AboutScreen
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.area.edit.EditAreaContentDialog
import io.openbeta.features.bookmarks.BookmarksScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.climb.edit.EditClimbContentDialog
import io.openbeta.features.climbfilter.ClimbFilterSheet
import io.openbeta.features.gallery.GalleryScreen
import io.openbeta.features.home.HomeScreen
import io.openbeta.features.home.SEARCH_EXPANDED_KEY
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.features.logbook.LogbookScreen
import io.openbeta.features.organization.OrganizationDialog
import io.openbeta.features.profile.ProfileScreen
import io.openbeta.features.settings.SettingsScreen
import io.openbeta.features.signin.SignInScreen
import io.openbeta.features.tick.TickDialog
import io.openbeta.features.ticklist.TickListScreen
import io.openbeta.navigation.NavEvent
import io.openbeta.navigation.Navigator
import io.openbeta.navigation.util.navigate
import io.openbeta.navigation.util.showDialog
import io.openbeta.ui.common.animation.fadeIn
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.scaleAndFadeIn
import io.openbeta.ui.common.animation.slideInLeft
import io.openbeta.ui.common.animation.slideInRight
import io.openbeta.ui.common.animation.slideInUp
import io.openbeta.ui.common.animation.slideOutLeft
import io.openbeta.ui.common.animation.slideOutRight
import io.openbeta.ui.common.systembar.SystemBarsController
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.compose.koinInject

private val navigationLogger = Logger.withTag("Navigation")

@Suppress("detekt:CyclomaticComplexMethod")
@Composable
internal fun MainNavGraph(
  navigator: Navigator = koinInject(),
  systemBarsController: SystemBarsController = koinInject<SystemBarsController>(),
  navController: NavHostController,
) {
  val currentBackStackEntry by navController.currentBackStackEntryAsState()
  LaunchedEffect(currentBackStackEntry) {
    if (currentBackStackEntry?.destination?.hasRoute<ImageViewerScreen>() == true) {
      systemBarsController.setLightIcons()
    } else {
      systemBarsController.resetIconColor()
    }
  }

  NavHost(
    navController = navController,
    startDestination = HomeScreen(),
  ) {
    composable<HomeScreen>(
      exitTransition = {
        when {
          targetState.destination.hasRoute(AboutScreen::class) -> slideOutRight()
          targetState.destination.hasRoute(BookmarksScreen::class) -> slideOutRight()
          targetState.destination.hasRoute(SettingsScreen::class) -> slideOutRight()
          targetState.destination.hasRoute(ProfileScreen::class) -> slideOutRight()
          targetState.destination.hasRoute(LogbookScreen::class) -> slideOutRight()
          else -> null
        }
      },
      popEnterTransition = {
        when {
          initialState.destination.hasRoute(AboutScreen::class) -> slideInLeft()
          initialState.destination.hasRoute(BookmarksScreen::class) -> slideInLeft()
          initialState.destination.hasRoute(SettingsScreen::class) -> slideInLeft()
          initialState.destination.hasRoute(ProfileScreen::class) -> slideInLeft()
          initialState.destination.hasRoute(LogbookScreen::class) -> slideInLeft()
          initialState.destination.hasRoute(ClimbScreen::class) -> fadeIn()
          initialState.destination.hasRoute(AreaScreen::class) -> fadeIn()
          else -> null
        }
      },
    ) { backStackEntry ->
      val screen = backStackEntry.toRoute<HomeScreen>()
      backStackEntry.savedStateHandle.get<Boolean>(SEARCH_EXPANDED_KEY)?.let { expanded ->
        screen.getViewModelSavedStateHandle(backStackEntry)[SEARCH_EXPANDED_KEY] = expanded
        backStackEntry.savedStateHandle[SEARCH_EXPANDED_KEY] = null
      }
      screen.Content()
    }
    composable<AreaScreen>(
      enterTransition = { scaleAndFadeIn() },
      exitTransition = {
        if (targetState.destination.hasRoute(GalleryScreen::class)) slideOutLeft() else null
      },
      popEnterTransition = {
        if (initialState.destination.hasRoute(GalleryScreen::class)) slideInRight() else null
      },
      popExitTransition = { fadeOut() },
    ) { backStackEntry ->
      val screen = backStackEntry.toRoute<AreaScreen>()
      screen.Content()
    }
    bottomSheet<ClimbFilterSheet> { backStackEntry ->
      val screen = backStackEntry.toRoute<ClimbFilterSheet>()
      screen.Content()
    }
    composable<EditAreaContentDialog>(
      enterTransition = { slideInUp() },
      exitTransition = { fadeOut() },
    ) { backStackEntry ->
      val dialog = backStackEntry.toRoute<EditAreaContentDialog>()
      dialog.Content()
    }
    composable<EditClimbContentDialog>(
      enterTransition = { slideInUp() },
      exitTransition = { fadeOut() },
    ) { backStackEntry ->
      val dialog = backStackEntry.toRoute<EditClimbContentDialog>()
      dialog.Content()
    }
    composable<ClimbScreen>(
      enterTransition = { scaleAndFadeIn() },
      exitTransition = {
        if (targetState.destination.hasRoute(GalleryScreen::class)) slideOutLeft() else null
      },
      popEnterTransition = {
        if (initialState.destination.hasRoute(GalleryScreen::class)) slideInRight() else null
      },
      popExitTransition = { fadeOut() },
    ) { backStackEntry ->
      val screen = backStackEntry.toRoute<ClimbScreen>()
      screen.Content()
    }
    composable<TickDialog>(
      enterTransition = { slideInUp() },
      exitTransition = { fadeOut() },
    ) { backStackEntry ->
      val dialog = backStackEntry.toRoute<TickDialog>()
      dialog.Content()
    }
    composable<ImageViewerScreen>(
      enterTransition = { scaleAndFadeIn() },
      exitTransition = null,
      popEnterTransition = null,
      popExitTransition = { fadeOut() },
    ) { backStackEntry ->
      val screen = backStackEntry.toRoute<ImageViewerScreen>()
      screen.Content()
    }
    composable<GalleryScreen>(
      enterTransition = { slideInLeft() },
      exitTransition = { null },
      popEnterTransition = { null },
      popExitTransition = { slideOutRight() },
    ) { backStackEntry ->
      val screen = backStackEntry.toRoute<GalleryScreen>()
      screen.Content()
    }
    dialog<OrganizationDialog> { backStackEntry ->
      val dialog = backStackEntry.toRoute<OrganizationDialog>()
      dialog.Content()
    }
    composable<SettingsScreen>(
      enterTransition = { slideInRight() },
      popExitTransition = { slideOutLeft() },
    ) { backStackEntry ->
      val screen = backStackEntry.toRoute<SettingsScreen>()
      screen.Content()
    }
    composable<AboutScreen>(
      enterTransition = { slideInRight() },
      popExitTransition = { slideOutLeft() },
    ) { backStackEntry ->
      val screen = backStackEntry.toRoute<AboutScreen>()
      screen.Content()
    }
    composable<SignInScreen>(
      enterTransition = { scaleAndFadeIn() },
      popExitTransition = { fadeOut() },
    ) { backStackEntry ->
      val screen = backStackEntry.toRoute<SignInScreen>()
      screen.Content()
    }
    composable<BookmarksScreen>(
      enterTransition = { slideInRight() },
      popExitTransition = { slideOutLeft() },
    ) { backstackEntry ->
      val screen = backstackEntry.toRoute<BookmarksScreen>()
      screen.Content()
    }
    composable<ProfileScreen>(
      enterTransition = {
        if (initialState.destination.hasRoute(HomeScreen::class)) slideInRight() else scaleAndFadeIn()
      },
      exitTransition = {
        if (targetState.destination.hasRoute(GalleryScreen::class)) slideOutLeft() else null
      },
      popEnterTransition = {
        if (initialState.destination.hasRoute(GalleryScreen::class)) slideInRight() else null
      },
      popExitTransition = {
        if (targetState.destination.hasRoute(HomeScreen::class)) slideOutLeft() else fadeOut()
      },
    ) { backstackEntry ->
      val screen = backstackEntry.toRoute<ProfileScreen>()
      screen.Content()
    }
    composable<LogbookScreen>(
      enterTransition = {
        if (initialState.destination.hasRoute(HomeScreen::class)) slideInRight() else scaleAndFadeIn()
      },
      popEnterTransition = null,
      exitTransition = null,
      popExitTransition = {
        if (targetState.destination.hasRoute(HomeScreen::class)) slideOutLeft() else fadeOut()
      },
    ) { backstackEntry ->
      val screen = backstackEntry.toRoute<LogbookScreen>()
      screen.Content()
    }
    composable<TickListScreen>(
      enterTransition = { scaleAndFadeIn() },
      exitTransition = null,
      popEnterTransition = null,
      popExitTransition = { fadeOut() },
    ) { backStackEntry ->
      val screen = backStackEntry.toRoute<TickListScreen>()
      screen.Content()
    }
  }

  LaunchedEffect("navigation") {
    navigator.navEvents.onEach { event ->
      if (navController.currentBackStackEntry?.lifecycle?.currentState != Lifecycle.State.RESUMED) {
        navigationLogger.i { "Dropping duplicate navigation event: $event" }
        return@onEach
      }

      when (event) {
        is NavEvent.Navigate -> navController.navigate(
          screen = event.screen,
          navOptions = event.navOptions,
        )

        is NavEvent.ShowDialog -> navController.showDialog(dialog = event.dialog)
        is NavEvent.ShowBottomSheet -> navController.navigate(event.bottomSheet)
        is NavEvent.PopBackstack -> {
          event.popUpTo?.let { popUpTo ->
            navController.popBackStack(
              route = popUpTo,
              inclusive = event.inclusive,
            )
          } ?: navController.popBackStack()

          event.savedStateValues.forEach { (key, value) ->
            navController.currentBackStackEntry?.savedStateHandle?.set(key = key, value = value)
          }
        }
      }
    }.launchIn(this)
  }
}
