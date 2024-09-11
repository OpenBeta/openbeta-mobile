package io.openbeta.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import cafe.adriel.voyager.navigator.CurrentScreen
import io.openbeta.features.search.SearchScreen
import io.openbeta.navigation.NavEvent
import io.openbeta.navigation.Navigator
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.compose.koinInject
import cafe.adriel.voyager.navigator.Navigator as VoyagerNavigator

@Composable
internal fun MainNavGraph(navigator: Navigator = koinInject()) {
  VoyagerNavigator(SearchScreen()) { voyagerNavigator ->
    CurrentScreen()

    LaunchedEffect("navigation") {
      navigator.navEvents.onEach {
        when (it) {
          is NavEvent.Navigate -> voyagerNavigator.push(it.screen)
          is NavEvent.PopBackstack -> voyagerNavigator.pop()
        }
      }.launchIn(this)
    }
  }
}
