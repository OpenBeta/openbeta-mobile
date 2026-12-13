package io.openbeta.notification.banner

import io.openbeta.notification.banner.BannerState.Hidden
import io.openbeta.notification.banner.BannerState.Visible
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Manages the app-wide banner state.
 *
 * Usage:
 * ```
 * // Show a banner
 * bannerManager.showBanner(
 *   message = "Uploading image...",
 *   type = BannerType.Info,
 *   showProgress = true
 * )
 *
 * // Hide the banner
 * bannerManager.hideBanner()
 * ```
 */
class BannerManager {

  private val _bannerState = MutableStateFlow<BannerState>(Hidden)

  /**
   * Current state of the banner.
   */
  val bannerState: StateFlow<BannerState> = _bannerState.asStateFlow()

  /**
   * Shows a banner with the specified configuration.
   * If a banner is already visible, it will be replaced with the new one.
   *
   * @param message The text message to display.
   * @param type The type/severity of the banner (affects styling).
   * @param showProgress Whether to show a progress indicator.
   */
  fun showBanner(
    message: String,
    type: BannerType = BannerType.Info,
    showProgress: Boolean = false,
  ): Unit = _bannerState.update {
    Visible(
      message = message,
      type = type,
      showProgress = showProgress,
    )
  }

  /**
   * Hides the currently visible banner.
   * If no banner is visible, this is a no-op.
   */
  fun hideBanner(): Unit = _bannerState.update { Hidden }
}
