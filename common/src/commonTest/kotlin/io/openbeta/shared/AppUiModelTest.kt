package io.openbeta.shared

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.settings.Theme
import io.openbeta.features.testfixtures.FakeAreaDownloadService
import io.openbeta.features.testfixtures.FakeImageUploadService
import io.openbeta.features.testfixtures.FakeLocationService
import io.openbeta.features.testfixtures.FakeMapSettingsRepository
import io.openbeta.features.testfixtures.FakeSettingsRepository
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.location.DeviceLocation
import io.openbeta.notification.banner.BannerState
import io.openbeta.notification.banner.BannerType
import io.openbeta.notification.snackbar.SnackbarEvent
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import openbeta.common.generated.resources.Res
import openbeta.common.generated.resources.area_download_failed_message
import openbeta.common.generated.resources.area_download_success_message
import openbeta.common.generated.resources.area_downloading_message
import openbeta.common.generated.resources.image_upload_failed_message
import openbeta.common.generated.resources.image_upload_success_message
import openbeta.common.generated.resources.image_uploading_message
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppUiModelTest {

  private val imageUploadBanner = BannerState.Visible(
    message = Res.string.image_uploading_message,
    type = BannerType.Info,
    showProgress = true,
  )
  private val areaDownloadBanner = BannerState.Visible(
    message = Res.string.area_downloading_message,
    type = BannerType.Info,
    showProgress = true,
  )

  private val testDispatcher = UnconfinedTestDispatcher()
  private val settingsRepository = FakeSettingsRepository()
  private val mapSettingsRepository = FakeMapSettingsRepository()
  private val locationService = FakeLocationService()
  private val snackbarManager = SnackbarManager()
  private val imageUploadService = FakeImageUploadService()
  private val areaDownloadService = FakeAreaDownloadService()
  private val uiModel = AppUiModel(
    settingsRepository = settingsRepository,
    mapSettingsRepository = mapSettingsRepository,
    locationService = locationService,
    snackbarManager = snackbarManager,
    imageUploadService = imageUploadService,
    areaDownloadService = areaDownloadService,
  )

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun themeComesFromSettings() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertEquals(Theme.System, awaitItem().theme)

      settingsRepository.theme.value = Theme.Dark

      assertEquals(Theme.Dark, awaitItem().theme)
    }
  }

  @Test
  fun dynamicColorComesFromSettings() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertFalse(awaitItem().dynamicColorSchemeEnabled)

      settingsRepository.dynamicColorSchemeEnabled.value = true

      assertTrue(awaitItem().dynamicColorSchemeEnabled)
    }
  }

  @Test
  fun satelliteComesFromMapSettings() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertFalse(awaitItem().satelliteEnabled)

      mapSettingsRepository.satelliteEnabled.value = true

      assertTrue(awaitItem().satelliteEnabled)
    }
  }

  @Test
  fun areaOutlineComesFromMapSettings() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertTrue(awaitItem().areaOutlineEnabled)

      mapSettingsRepository.areaOutlineEnabled.value = false

      assertFalse(awaitItem().areaOutlineEnabled)
    }
  }

  @Test
  fun deviceLocationComesFromLocationService() = runTest(testDispatcher) {
    val location = DeviceLocation(
      longitude = -105.28,
      latitude = 39.93,
      accuracy = 5.0,
    )

    uiModel.uiStates().test {
      assertNull(awaitItem().deviceLocation)

      locationService.deviceLocation.emit(location)

      assertEquals(location, awaitItem().deviceLocation)
    }
  }

  @Test
  fun bannerIsShownWhileImageIsUploading() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertEquals(BannerState.Hidden, awaitItem().bannerState)

      imageUploadService.uploadInProgress.value = true
      assertEquals(imageUploadBanner, awaitItem().bannerState)

      imageUploadService.uploadInProgress.value = false
      assertEquals(BannerState.Hidden, awaitItem().bannerState)
    }
  }

  @Test
  fun bannerIsShownWhileAreaIsDownloading() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertEquals(BannerState.Hidden, awaitItem().bannerState)

      areaDownloadService.downloadInProgress.value = true
      assertEquals(areaDownloadBanner, awaitItem().bannerState)

      areaDownloadService.downloadInProgress.value = false
      assertEquals(BannerState.Hidden, awaitItem().bannerState)
    }
  }

  @Test
  fun imageUploadBannerTakesPriorityOverAreaDownload() = runTest(testDispatcher) {
    imageUploadService.uploadInProgress.value = true
    areaDownloadService.downloadInProgress.value = true

    uiModel.uiStates().test {
      assertEquals(imageUploadBanner, awaitItem().bannerState)

      imageUploadService.uploadInProgress.value = false

      assertEquals(areaDownloadBanner, awaitItem().bannerState)
    }
  }

  @Test
  fun finishedImageUploadShowsSnackbar() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem()

      snackbarManager.snackbarEvents.test {
        imageUploadService.uploadResults.emit(Ok(Unit))

        assertEquals(SnackbarEvent(Res.string.image_upload_success_message), awaitItem())
      }
    }
  }

  @Test
  fun failedImageUploadShowsSnackbar() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem()

      snackbarManager.snackbarEvents.test {
        imageUploadService.uploadResults.emit(Err(Error.Network))

        assertEquals(SnackbarEvent(Res.string.image_upload_failed_message), awaitItem())
      }
    }
  }

  @Test
  fun finishedAreaDownloadShowsSnackbar() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem()

      snackbarManager.snackbarEvents.test {
        areaDownloadService.downloadResults.emit(Ok(Unit))

        assertEquals(SnackbarEvent(Res.string.area_download_success_message), awaitItem())
      }
    }
  }

  @Test
  fun failedAreaDownloadShowsSnackbar() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem()

      snackbarManager.snackbarEvents.test {
        areaDownloadService.downloadResults.emit(Err(Error.Network))

        assertEquals(SnackbarEvent(Res.string.area_download_failed_message), awaitItem())
      }
    }
  }
}
