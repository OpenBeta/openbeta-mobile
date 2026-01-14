package io.openbeta.deeplink

import io.openbeta.features.area.AreaScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.profile.ProfileScreen
import io.openbeta.navigation.Navigator
import io.openbeta.util.common.log.log

/**
 * This class is responsible for handling deeplinks and navigating appropriately.
 */
class DeeplinkHandler(
  private val navigator: Navigator,
) {

  /**
   * Navigates back to the previous screen.
   */
  suspend fun navigateBack() {
    navigator.popBackStack()
  }

  /**
   * Navigates to the appropriate screen based on the [deeplink].
   */
  suspend fun handleDeeplink(deeplink: Deeplink) {
    log.i { "Deeplink received: $deeplink" }
    when (deeplink.path) {
      "area" -> handleAreaDeeplink(deeplink)
      "climb" -> handleClimbDeeplink(deeplink)
      "u" -> handleProfileDeeplink(deeplink)
      else -> error("Unknown deeplink path: ${deeplink.path}")
    }
  }

  private suspend fun handleAreaDeeplink(deeplink: Deeplink) {
    val areaScreen = AreaScreen(
      id = deeplink.parameters.first(),
    )
    navigator.navigate(areaScreen)
  }

  private suspend fun handleClimbDeeplink(deeplink: Deeplink) {
    val areaScreen = ClimbScreen(
      id = deeplink.parameters.first(),
    )
    navigator.navigate(areaScreen)
  }

  private suspend fun handleProfileDeeplink(deeplink: Deeplink) {
    val areaScreen = ProfileScreen(
      username = deeplink.parameters.first(),
    )
    navigator.navigate(areaScreen)
  }
}
