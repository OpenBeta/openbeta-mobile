package io.openbeta.ui.common.web

import io.openbeta.util.common.result.ErrorOr

/**
 * Opens urls in the external browser.
 */
interface WebLauncher {

  /**
   * Open the given [url] in the external browser.
   *
   * @return [ErrorOr] indicating if the external browser opened successfully.
   */
  fun openUrl(url: String): ErrorOr<Unit>
}
