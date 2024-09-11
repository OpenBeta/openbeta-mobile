package io.openbeta.navigation

import cafe.adriel.voyager.core.screen.Screen

sealed class NavEvent {

  data class Navigate(val screen: Screen) : NavEvent()

  data object PopBackstack : NavEvent()
}
