package io.openbeta.features.downloads

import app.cash.turbine.test
import io.openbeta.data.area.DownloadedArea
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.downloads.DownloadsUiAction.AreaClick
import io.openbeta.features.downloads.DownloadsUiAction.BackClick
import io.openbeta.features.downloads.DownloadsUiAction.DeleteArea
import io.openbeta.features.downloads.DownloadsUiAction.DeleteDialogConfirmClick
import io.openbeta.features.downloads.DownloadsUiAction.DeleteDialogDismissClick
import io.openbeta.features.downloads.DownloadsUiAction.RefreshClick
import io.openbeta.features.downloads.DownloadsUiAction.RetryClick
import io.openbeta.features.testfixtures.FakeAreaDownloadService
import io.openbeta.features.testfixtures.FakeAreaDownloadService.DownloadRequest
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.notification.snackbar.SnackbarEvent
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DownloadsUiModelTest {

  private val area = downloadedArea("area")
  private val otherArea = downloadedArea("otherArea")
  private val loaded = DownloadsContent.Loaded(areas = listOf(area, otherArea))

  private val testDispatcher = UnconfinedTestDispatcher()
  private val areaDownloadService = FakeAreaDownloadService(listOf(area, otherArea))
  private val snackbarManager = SnackbarManager()
  private var goBackCount = 0
  private val areaNavKeys = mutableListOf<AreaNavKey>()
  private val uiModel = DownloadsUiModel(
    navigator = DownloadsNavigator(
      onGoBack = { goBackCount++ },
      onGoToArea = { areaNavKeys += it },
    ),
    areaDownloadService = areaDownloadService,
    snackbarManager = snackbarManager,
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
  fun downloadedAreasAreLoadedAfterLoading() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertEquals(DownloadsContent.Loading, awaitItem().content)
      assertEquals(loaded, awaitItem().content)
      expectNoEvents()
    }
  }

  @Test
  fun readErrorShowsError() = runTest(testDispatcher) {
    areaDownloadService.readError = Error.DbError.ReadError

    uiModel.uiStates().test {
      assertEquals(DownloadsContent.Loading, awaitItem().content)
      assertEquals(DownloadsContent.Error, awaitItem().content)
      expectNoEvents()
    }
  }

  @Test
  fun retryClickReloadsDownloadedAreas() = runTest(testDispatcher) {
    areaDownloadService.readError = Error.DbError.ReadError

    uiModel.uiStates().test {
      val errorState = awaitState { it.content == DownloadsContent.Error }

      areaDownloadService.readError = null
      expectNoEvents()

      errorState.onAction(RetryClick)
      awaitState { it.content == loaded }
    }
  }

  @Test
  fun areaIsRefreshingWhileItOrAnAncestorIsDownloading() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitState { it.content == loaded }

      areaDownloadService.downloadingAreaIds.value = setOf("area")
      assertEquals(loaded.copy(refreshingAreaIds = setOf("area")), awaitItem().content)

      areaDownloadService.downloadingAreaIds.value = setOf("usa")
      assertEquals(loaded.copy(refreshingAreaIds = setOf("area", "otherArea")), awaitItem().content)

      areaDownloadService.downloadingAreaIds.value = emptySet()
      assertEquals(loaded, awaitItem().content)
    }
  }

  @Test
  fun backClickGoesBack() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitState { it.content == loaded }.onAction(BackClick)

      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun areaClickGoesToArea() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitState { it.content == loaded }.onAction(AreaClick(area))

      assertEquals(
        listOf(
          AreaNavKey(
            id = area.id,
            name = area.name,
            path = area.path,
          ),
        ),
        areaNavKeys,
      )
    }
  }

  @Test
  fun refreshClickDownloadsAreaAgain() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitState { it.content == loaded }.onAction(RefreshClick(area))

      assertEquals(
        listOf(
          DownloadRequest(
            id = area.id,
            ancestorIds = area.ancestorIds,
            includeImages = area.includesImages,
          ),
        ),
        areaDownloadService.downloadRequests,
      )
    }
  }

  @Test
  fun deleteAreaAsksForConfirmation() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitState { it.content == loaded }.onAction(DeleteArea(area))

      assertEquals(loaded.copy(areaPendingDelete = area), awaitItem().content)
    }
  }

  @Test
  fun deleteDialogDismissClickKeepsArea() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitState { it.content == loaded }.onAction(DeleteArea(area))
      awaitItem().onAction(DeleteDialogDismissClick)

      assertEquals(loaded, awaitItem().content)
    }
  }

  @Test
  fun deleteDialogConfirmClickRemovesArea() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitState { it.content == loaded }.onAction(DeleteArea(area))
      awaitItem().onAction(DeleteDialogConfirmClick)

      awaitState { it.content == DownloadsContent.Loaded(areas = listOf(otherArea)) }
    }
  }

  @Test
  fun deleteErrorShowsSnackbarAndKeepsArea() = runTest(testDispatcher) {
    areaDownloadService.removeError = Error.DbError.WriteError

    uiModel.uiStates().test {
      awaitState { it.content == loaded }.onAction(DeleteArea(area))
      val pendingDeleteState = awaitItem()

      snackbarManager.snackbarEvents.test {
        pendingDeleteState.onAction(DeleteDialogConfirmClick)

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
      assertEquals(loaded, awaitItem().content)
    }
  }

  private fun downloadedArea(id: String) = DownloadedArea(
    id = id,
    name = "Area",
    path = listOf("USA", "Area"),
    ancestorIds = listOf("usa", id),
    imageByteSum = 0,
    includesImages = true,
    lastUpdated = LocalDate(
      year = 2026,
      month = 12,
      day = 28,
    ),
  )
}
