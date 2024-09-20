package io.openbeta.navigation

sealed class NavEvent {

  data class Navigate(val screen: Screen) : NavEvent()

  data class ShowDialog(val dialog: Dialog) : NavEvent()

  data object PopBackstack : NavEvent()
}
