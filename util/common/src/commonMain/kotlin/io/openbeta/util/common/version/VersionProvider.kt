package io.openbeta.util.common.version

interface VersionProvider {

  /**
   * The user-facing version of the app.
   */
  val version: String
}
