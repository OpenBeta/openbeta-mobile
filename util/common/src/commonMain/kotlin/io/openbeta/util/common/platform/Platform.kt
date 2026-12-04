package io.openbeta.util.common.platform

/**
 * Used to determine capabilities of the current platform (iOS or Android).
 */
expect object Platform {

  /**
   * Does this platform support dynamic color schemes.
   */
  val dynamicColorSchemeSupported: Boolean
}
