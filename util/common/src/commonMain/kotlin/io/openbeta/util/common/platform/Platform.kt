package io.openbeta.util.common.platform

/**
 * Used to determine capabilities of the current platform (iOS or Android)
 */
@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect object Platform {

  /**
   * Does this platform support dynamic color schemes
   */
  val dynamicColorSchemeSupported: Boolean
}
