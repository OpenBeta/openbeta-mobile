package io.openbeta.ui.common.web

import io.openbeta.util.common.result.Result

/**
 * Opens urls in the external browser.
 */
interface WebLauncher {

  /**
   * Open the given [url] in the external browser.
   *
   * @return [Result] indicating if the external browser opened successfully.
   */
  fun openUrl(url: String): Result<Unit>
}
