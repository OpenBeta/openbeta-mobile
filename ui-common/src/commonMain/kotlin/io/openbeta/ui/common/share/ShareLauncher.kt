package io.openbeta.ui.common.share

import io.openbeta.util.common.result.ErrorOr

/**
 * Launches the share menu with the given content.
 */
interface ShareLauncher {

  /**
   * Launch the share menu for [content].
   *
   * @return [ErrorOr] indicating if the share menu was launched successfully.
   */
  fun launchShareMenu(content: String): ErrorOr<Unit>
}
