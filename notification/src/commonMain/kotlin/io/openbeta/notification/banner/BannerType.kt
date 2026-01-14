package io.openbeta.notification.banner

/**
 * Defines the type/severity of a banner notification. This is primarily used for styling.
 */
enum class BannerType {

  /**
   * Informational banner (e.g., upload in progress, syncing).
   */
  Info,

  /**
   * Warning banner for non-critical issues (e.g. device offline).
   */
  Warning,

  /**
   * Error banner for failures or critical issues (e.g. upload failed).
   */
  Error,
}
