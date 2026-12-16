package io.openbeta.notification.banner

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class BannerManagerTest {

  private val bannerManager = BannerManager()

  @Test
  fun bannerStateFollowsShowAndHide() = runTest {
    bannerManager.bannerState.test {
      assertEquals(BannerState.Hidden, awaitItem())

      bannerManager.showBanner(message = "Downloading")
      assertEquals(BannerState.Visible(message = "Downloading"), awaitItem())

      bannerManager.hideBanner()
      assertEquals(BannerState.Hidden, awaitItem())
    }
  }

  @Test
  fun showBannerReplacesVisibleBanner() = runTest {
    bannerManager.bannerState.test {
      assertEquals(BannerState.Hidden, awaitItem())

      bannerManager.showBanner(
        message = "Downloading",
        showProgress = true,
      )
      assertEquals(
        BannerState.Visible(
          message = "Downloading",
          showProgress = true,
        ),
        awaitItem(),
      )

      bannerManager.showBanner(
        message = "Download failed",
        type = BannerType.Error,
      )
      assertEquals(
        BannerState.Visible(
          message = "Download failed",
          type = BannerType.Error,
          showProgress = false,
        ),
        awaitItem(),
      )
    }
  }
}
