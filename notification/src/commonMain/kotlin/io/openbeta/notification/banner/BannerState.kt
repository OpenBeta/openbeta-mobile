package io.openbeta.notification.banner

import org.jetbrains.compose.resources.StringResource

/**
 * Represents the current state of the app-wide banner.
 */
sealed interface BannerState {

  /**
   * No banner is currently displayed.
   */
  data object Hidden : BannerState

  /**
   * A banner is currently visible with the specified configuration.
   *
   * @param message The text message to display in the banner.
   * @param type The type/severity of the banner. This determines visual styling.
   * @param showProgress Whether to show a progress indicator (e.g., circular spinner).
   */
  data class Visible(
    val message: StringResource,
    val type: BannerType = BannerType.Info,
    val showProgress: Boolean = false,
  ) : BannerState
}
