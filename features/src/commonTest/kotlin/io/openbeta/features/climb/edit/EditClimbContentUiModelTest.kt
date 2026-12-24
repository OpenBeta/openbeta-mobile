package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import app.cash.turbine.test
import com.github.michaelbull.result.Ok
import io.openbeta.data.climb.Climb
import io.openbeta.features.climb.edit.EditClimbContentUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbContentUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbContentUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbContentUiAction.SaveClick
import io.openbeta.features.testfixtures.FakeClimbRepository
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.climb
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

class EditClimbContentUiModelTest {

  private val savedClimb = climb()

  private val testDispatcher = UnconfinedTestDispatcher()
  private val climbRepository = FakeClimbRepository(listOf(savedClimb))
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
    uiModel(EditClimbContentType.Location).uiStates().test {
      val uiState = awaitItem()

      assertEquals("Content", uiState.contentState.text.toString())
      assertEquals(EditClimbContentType.Location, uiState.type)
      assertFalse(uiState.loading)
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
      assertSaved(savedClimb)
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
    climbRepository.writeError = Error.Network

    uiModel().uiStates().test {
      awaitItem().onAction(SaveClick)

      assertEquals(1, goBackCount)
      assertSaved(savedClimb)
    }
  }

  @Test
  fun saveClickSavesDescriptionAndGoesBack() = assertSavedAfterEditing(
    type = EditClimbContentType.Description,
    expected = savedClimb.copy(description = savedClimb.description.copy(general = "New content")),
  )

  @Test
  fun saveClickSavesLocationAndGoesBack() = assertSavedAfterEditing(
    type = EditClimbContentType.Location,
    expected = savedClimb.copy(description = savedClimb.description.copy(location = "New content")),
  )

  @Test
  fun saveClickSavesProtectionAndGoesBack() = assertSavedAfterEditing(
    type = EditClimbContentType.Protection,
    expected = savedClimb.copy(description = savedClimb.description.copy(protection = "New content")),
  )

  @Test
  fun savingShowsLoading() = runTest(testDispatcher) {
    climbRepository.writeDelay = 1.seconds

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
    climbRepository.writeError = Error.Network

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
    type: EditClimbContentType,
    expected: Climb,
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

  private suspend fun assertSaved(expected: Climb) =
    assertEquals(Ok(expected), climbRepository.getClimb(expected.id).first())

  private fun uiModel(type: EditClimbContentType = EditClimbContentType.Description) = EditClimbContentUiModel(
    navKey = EditClimbContentNavKey(
      id = savedClimb.id,
      content = "Content",
      type = type,
    ),
    navigator = EditClimbContentNavigator(onGoBack = { goBackCount++ }),
    climbRepository = climbRepository,
    snackbarManager = snackbarManager,
  )
}
