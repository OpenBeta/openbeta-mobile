package io.openbeta.ui.common.share

/**
 * Launches the share menu with the given content
 */
interface ShareLauncher {

  /**
   * Launch the share menu for [content]
   */
  fun launchShareMenu(content: String)
}
