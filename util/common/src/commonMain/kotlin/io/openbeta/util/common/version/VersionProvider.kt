package io.openbeta.util.common.version

/**
 * Provides the version of the app.
 */
interface VersionProvider {

  /**
   * The user-facing version of the app.
   */
  val version: String
}
