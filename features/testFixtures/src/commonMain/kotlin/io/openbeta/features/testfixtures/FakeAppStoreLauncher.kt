package io.openbeta.features.testfixtures

import io.openbeta.ui.common.appstore.AppStoreLauncher

/**
 * [AppStoreLauncher] that counts launches.
 */
class FakeAppStoreLauncher : AppStoreLauncher {

  /**
   * Number of times the app store was launched.
   */
  var launchCount = 0
    private set

  override suspend fun launchAppStore() {
    launchCount++
  }
}
