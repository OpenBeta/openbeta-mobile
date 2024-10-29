package io.openbeta.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import androidx.navigation.toRoute
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.bookmarks.BookmarksScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.gallery.GalleryScreen
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.features.organization.OrganizationDialog
import io.openbeta.features.search.SearchScreen
import io.openbeta.features.settings.SettingsScreen
import io.openbeta.features.signin.SignInScreen
import io.openbeta.navigation.NavEvent
import io.openbeta.navigation.Navigator
import io.openbeta.navigation.util.navigate
import io.openbeta.navigation.util.showDialog
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.compose.koinInject

@Composable
internal fun MainNavGraph(
  navigator: Navigator = koinInject(),
  navController: NavHostController = rememberNavController(),
) {
  NavHost(
    navController = navController,
    startDestination = SearchScreen(),
  ) {
    composable<SearchScreen> { backStackEntry ->
      val screen = backStackEntry.toRoute<SearchScreen>()
      screen.Content()
    }
    composable<AreaScreen> { backStackEntry ->
      val screen = backStackEntry.toRoute<AreaScreen>()
      screen.Content()
    }
    composable<ClimbScreen> { backStackEntry ->
      val screen = backStackEntry.toRoute<ClimbScreen>()
      screen.Content()
    }
    composable<ImageViewerScreen> { backStackEntry ->
      val screen = backStackEntry.toRoute<ImageViewerScreen>()
      screen.Content()
    }
    composable<GalleryScreen> { backStackEntry ->
      val screen = backStackEntry.toRoute<GalleryScreen>()
      screen.Content()
    }
    dialog<OrganizationDialog> { backStackEntry ->
      val dialog = backStackEntry.toRoute<OrganizationDialog>()
      dialog.Content()
    }
    composable<SettingsScreen> { backStackEntry ->
      val screen = backStackEntry.toRoute<SettingsScreen>()
      screen.Content()
    }
    composable<SignInScreen> { backStackEntry ->
      val screen = backStackEntry.toRoute<SignInScreen>()
      screen.Content()
    }
    composable<BookmarksScreen> { backstackEntry ->
      val screen = backstackEntry.toRoute<BookmarksScreen>()
      screen.Content()
    }
  }

  LaunchedEffect("navigation") {
    navigator.navEvents.onEach { event ->
      when (event) {
        is NavEvent.Navigate -> navController.navigate(
          screen = event.screen,
          navOptions = event.navOptions,
        )

        is NavEvent.ShowDialog -> navController.showDialog(
          dialog = event.dialog,
          navOptions = event.navOptions,
        )

        is NavEvent.PopBackstack -> event.popUpTo?.let {
          navController.popBackStack(
            route = it,
            inclusive = event.inclusive,
          )
        } ?: navController.popBackStack()
      }
    }.launchIn(this)
  }
}
