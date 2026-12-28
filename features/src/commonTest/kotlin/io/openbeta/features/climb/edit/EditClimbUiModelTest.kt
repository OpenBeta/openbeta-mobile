package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.github.michaelbull.result.Ok
import io.openbeta.data.climb.Climb
import io.openbeta.features.climb.edit.EditClimbUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbUiAction.SaveClick
import io.openbeta.features.climb.edit.EditClimbUiState.Loaded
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
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class EditClimbUiModelTest {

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
  fun savedDetailsAreShown() = testLoaded { uiState ->
    assertEquals(savedClimb.name, uiState.form.name)
    assertFalse(uiState.form.hasChanges)
    assertFalse(uiState.saving)
    assertFalse(uiState.showingErrors)
  }

  @Test
  fun loadErrorShowsSnackbarAndGoesBack() = runTest(testDispatcher) {
    climbRepository.readError = Error.Network

    snackbarManager.snackbarEvents.test {
      val snackbarEvents = this
      uiModel(savedClimb).uiStates().test {
        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), snackbarEvents.awaitItem())
        assertEquals(1, goBackCount)
        cancelAndIgnoreRemainingEvents()
      }
    }
  }

  @Test
  fun saveClickSavesChangesAndGoesBack() = testLoaded { uiState ->
    uiState.form.nameState.setTextAndPlaceCursorAtEnd(" New name ")
    uiState.onAction(SaveClick)

    assertEquals(1, goBackCount)
    assertSaved(savedClimb.copy(name = "New name"))
  }

  @Test
  fun saveClickWithoutChangesGoesBackWithoutSaving() = testLoaded { uiState ->
    climbRepository.writeError = Error.Network
    uiState.onAction(SaveClick)

    assertEquals(1, goBackCount)
  }

  @Test
  fun saveClickWithoutNameShowsErrorsWithoutSaving() = testLoaded { uiState ->
    uiState.form.nameState.setTextAndPlaceCursorAtEnd(" ")
    assertFalse(uiState.form.isNameValid)
    uiState.onAction(SaveClick)

    awaitLoaded { it.showingErrors }
    assertEquals(0, goBackCount)
    assertSaved(savedClimb)

    uiState.form.nameState.setTextAndPlaceCursorAtEnd("New name")
    assertTrue(uiState.form.isNameValid)
    uiState.onAction(SaveClick)

    assertEquals(1, goBackCount)
    assertSaved(savedClimb.copy(name = "New name"))
  }

  @Test
  fun closeClickWithoutChangesGoesBack() = testLoaded { uiState ->
    uiState.onAction(CloseClick)

    assertEquals(1, goBackCount)
  }

  @Test
  fun discardConfirmClickGoesBackWithoutSaving() = testLoaded { uiState ->
    uiState.form.nameState.setTextAndPlaceCursorAtEnd("New name")
    uiState.onAction(CloseClick)
    awaitLoaded { it.showingDiscardDialog }
    assertEquals(0, goBackCount)

    uiState.onAction(DiscardConfirmClick)
    awaitLoaded { !it.showingDiscardDialog }
    assertEquals(1, goBackCount)
    assertSaved(savedClimb)
  }

  @Test
  fun discardDismissClickKeepsEditing() = testLoaded { uiState ->
    uiState.form.nameState.setTextAndPlaceCursorAtEnd("New name")
    uiState.onAction(CloseClick)
    awaitLoaded { it.showingDiscardDialog }

    uiState.onAction(DiscardDismissClick)
    awaitLoaded { !it.showingDiscardDialog }
    assertEquals("New name", uiState.form.name)
    assertEquals(0, goBackCount)
  }

  @Test
  fun savingIsShownUntilSaved() = testLoaded { uiState ->
    climbRepository.writeDelay = 1.seconds
    uiState.form.nameState.setTextAndPlaceCursorAtEnd("New name")
    uiState.onAction(SaveClick)

    awaitLoaded { it.saving }
    assertEquals(0, goBackCount)

    awaitLoaded { !it.saving }
    assertEquals(1, goBackCount)
  }

  @Test
  fun saveErrorShowsSnackbarAndStaysOpen() = testLoaded { uiState ->
    climbRepository.writeError = Error.Network
    uiState.form.nameState.setTextAndPlaceCursorAtEnd("New name")

    snackbarManager.snackbarEvents.test {
      uiState.onAction(SaveClick)

      assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
    }
    assertEquals(0, goBackCount)
  }

  private fun testLoaded(
    climb: Climb = savedClimb,
    block: suspend ReceiveTurbine<EditClimbUiState>.(Loaded) -> Unit,
  ) = runTest(testDispatcher) {
    uiModel(climb).uiStates().test {
      block(awaitLoaded())
      cancelAndIgnoreRemainingEvents()
    }
  }

  private suspend fun ReceiveTurbine<EditClimbUiState>.awaitLoaded(predicate: (Loaded) -> Boolean = { true }) =
    assertIs<Loaded>(awaitState { it is Loaded && predicate(it) })

  private suspend fun assertSaved(expected: Climb) =
    assertEquals(Ok(expected), climbRepository.getClimb(expected.id).first())

  private fun uiModel(climb: Climb) = EditClimbUiModel(
    navKey = EditClimbNavKey(climbId = climb.id),
    navigator = EditClimbNavigator(onGoBack = { goBackCount++ }),
    climbRepository = climbRepository,
    snackbarManager = snackbarManager,
  )
}
