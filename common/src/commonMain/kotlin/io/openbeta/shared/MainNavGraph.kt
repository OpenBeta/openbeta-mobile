package io.openbeta.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import io.openbeta.navigation.NavEvent
import io.openbeta.navigation.Navigator
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.compose.koinInject

@Composable
internal fun MainNavGraph(
  navigator: Navigator = koinInject(),
) {
  val localVoyagerNavigator = LocalNavigator.currentOrThrow

  LaunchedEffect("navigation") {
    navigator.navEvents.onEach {
      when (it) {
        is NavEvent.Navigate -> localVoyagerNavigator.push(it.screen)
        is NavEvent.PopBackstack -> localVoyagerNavigator.pop()
      }
    }.launchIn(this)
  }
}
