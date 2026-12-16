package io.openbeta.deeplink

import androidx.navigation3.runtime.NavKey
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.profile.ProfileNavKey
import io.openbeta.util.common.log.log
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * This class is responsible for handling deeplinks and navigating appropriately.
 */
class DeeplinkHandler {

  private val _navKeys = Channel<NavKey>(capacity = 1)

  /**
   * Flow of destinations to navigate to for received deeplinks.
   */
  val navKeys: Flow<NavKey> = _navKeys.receiveAsFlow()

  /**
   * Navigates to the appropriate screen based on the [deeplink].
   */
  suspend fun handleDeeplink(deeplink: Deeplink) {
    log.i { "Deeplink received: $deeplink" }
    val navKey = when (deeplink.path) {
      "area" -> AreaNavKey(id = deeplink.parameters.first())
      "climb" -> ClimbNavKey(id = deeplink.parameters.first())
      "u" -> ProfileNavKey(userId = deeplink.parameters.first())
      else -> error("Unknown deeplink path: ${deeplink.path}")
    }
    _navKeys.send(navKey)
  }
}
