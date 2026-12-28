package io.openbeta.features.area.edit

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import app.cash.turbine.test
import com.github.michaelbull.result.Ok
import io.openbeta.data.area.Area
import io.openbeta.features.area.edit.EditAreaContentUiAction.CloseClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.DiscardConfirmClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.DiscardDismissClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.SaveClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.TabClick
import io.openbeta.features.common.EditorTab
import io.openbeta.features.testfixtures.FakeAreaRepository
import io.openbeta.features.testfixtures.area
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.notification.snackbar.SnackbarEvent
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.time.Duration.Companion.seconds

class EditAreaContentUiModelTest {

  private val savedArea = area()

  private val testDispatcher = UnconfinedTestDispatcher()
  private val areaRepository = FakeAreaRepository(listOf(savedArea))
  private val snackbarManager = SnackbarManager()
  private var goBackCount = 0

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun currentContentIsShown() = runTest(testDispatcher) {
    uiModel(EditAreaContentType.Location).uiStates().test {
      val uiState = awaitItem()

      assertEquals("Content", uiState.contentState.text.toString())
      assertEquals(EditAreaContentType.Location, uiState.type)
      assertFalse(uiState.loading)
    }
  }

  @Test
  fun tabClickSwitchesTabAndKeepsEdits() = runTest(testDispatcher) {
    uiModel().uiStates().test {
      val uiState = awaitItem()
      assertEquals(EditorTab.Edit, uiState.selectedTab)
      uiState.contentState.setTextAndPlaceCursorAtEnd("New content")

      uiState.onAction(TabClick(EditorTab.Preview))
      awaitState { it.selectedTab == EditorTab.Preview }

      uiState.onAction(TabClick(EditorTab.Edit))
      val editState = awaitState { it.selectedTab == EditorTab.Edit }
      assertEquals("New content", editState.contentState.text.toString())
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun closeClickWithUnchangedContentGoesBack() = runTest(testDispatcher) {
    uiModel().uiStates().test {
      val uiState = awaitItem()
      assertFalse(uiState.hasChanges)
      uiState.onAction(CloseClick)

      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun closeClickWithOnlyWhitespaceAddedGoesBack() = runTest(testDispatcher) {
    uiModel().uiStates().test {
      val uiState = awaitItem()
      uiState.contentState.setTextAndPlaceCursorAtEnd("Content \n")
      uiState.onAction(CloseClick)

      assertEquals(1, goBackCount)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun discardConfirmClickGoesBackWithoutSaving() = runTest(testDispatcher) {
    uiModel().uiStates().test {
      val uiState = awaitItem()
      uiState.contentState.setTextAndPlaceCursorAtEnd("New content")
      uiState.onAction(CloseClick)

      awaitState { it.hasChanges && it.showingDiscardDialog }
      assertEquals(0, goBackCount)

      uiState.onAction(DiscardConfirmClick)
      awaitState { !it.showingDiscardDialog }
      assertEquals(1, goBackCount)
      assertSaved(savedArea)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun discardDismissClickKeepsEditing() = runTest(testDispatcher) {
    uiModel().uiStates().test {
      val uiState = awaitItem()
      uiState.contentState.setTextAndPlaceCursorAtEnd("New content")
      uiState.onAction(CloseClick)
      awaitState { it.showingDiscardDialog }

      uiState.onAction(DiscardDismissClick)
      awaitState { !it.showingDiscardDialog }
      assertEquals("New content", uiState.contentState.text.toString())
      assertEquals(0, goBackCount)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun saveClickWithUnchangedContentGoesBackWithoutSaving() = runTest(testDispatcher) {
    areaRepository.writeError = Error.Network

    uiModel().uiStates().test {
      awaitItem().onAction(SaveClick)

      assertEquals(1, goBackCount)
      assertSaved(savedArea)
    }
  }

  @Test
  fun saveClickSavesDescriptionAndGoesBack() = assertSavedAfterEditing(
    type = EditAreaContentType.Description,
    expected = savedArea.copy(description = "New content"),
  )

  @Test
  fun saveClickSavesLocationAndGoesBack() = assertSavedAfterEditing(
    type = EditAreaContentType.Location,
    expected = savedArea.copy(areaLocation = "New content"),
  )

  @Test
  fun savingShowsLoading() = runTest(testDispatcher) {
    areaRepository.writeDelay = 1.seconds

    uiModel().uiStates().test {
      val uiState = awaitItem()
      uiState.contentState.setTextAndPlaceCursorAtEnd("New content")
      uiState.onAction(SaveClick)

      awaitState { it.loading }
      assertEquals(0, goBackCount)

      awaitState { !it.loading }
      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun saveErrorShowsSnackbarAndStaysOpen() = runTest(testDispatcher) {
    areaRepository.writeError = Error.Network

    uiModel().uiStates().test {
      val uiState = awaitItem()
      uiState.contentState.setTextAndPlaceCursorAtEnd("New content")

      snackbarManager.snackbarEvents.test {
        uiState.onAction(SaveClick)

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
      assertEquals(0, goBackCount)
      cancelAndIgnoreRemainingEvents()
    }
  }

  private fun assertSavedAfterEditing(
    type: EditAreaContentType,
    expected: Area,
  ) = runTest(testDispatcher) {
    uiModel(type).uiStates().test {
      val uiState = awaitItem()
      uiState.contentState.setTextAndPlaceCursorAtEnd("New content")
      uiState.onAction(SaveClick)

      assertEquals(1, goBackCount)
      assertSaved(expected)
      cancelAndIgnoreRemainingEvents()
    }
  }

  private suspend fun assertSaved(expected: Area) =
    assertEquals(Ok(expected), areaRepository.getArea(expected.id).first())

  private fun uiModel(type: EditAreaContentType = EditAreaContentType.Description) = EditAreaContentUiModel(
    navKey = EditAreaContentNavKey(
      id = savedArea.id,
      content = "Content",
      type = type,
    ),
    navigator = EditAreaContentNavigator(onGoBack = { goBackCount++ }),
    areaRepository = areaRepository,
    snackbarManager = snackbarManager,
  )
}
