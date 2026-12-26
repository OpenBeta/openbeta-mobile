package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.github.michaelbull.result.Ok
import io.openbeta.data.climb.Climb
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.SaveClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiState.Loaded
import io.openbeta.features.climb.edit.EditClimbDescriptionUiState.Loading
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
import kotlin.time.Duration.Companion.seconds

class EditClimbDescriptionUiModelTest {

  private val savedClimb = climb()

  private val testDispatcher = UnconfinedTestDispatcher()
  private val climbRepository = FakeClimbRepository(listOf(savedClimb))
  private val snackbarManager = SnackbarManager()
  private var goBackCount = 0
  private val uiModel = EditClimbDescriptionUiModel(
    navKey = EditClimbDescriptionNavKey(climbId = savedClimb.id),
    navigator = EditClimbDescriptionNavigator(onGoBack = { goBackCount++ }),
    climbRepository = climbRepository,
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
  fun savedDescriptionIsShown() = testLoaded { uiState ->
    assertEquals(savedClimb.description.general, uiState.form.description)
    assertFalse(uiState.saving)
  }

  @Test
  fun loadErrorShowsSnackbarAndGoesBack() = runTest(testDispatcher) {
    climbRepository.readError = Error.Network

    snackbarManager.snackbarEvents.test {
      uiModel.uiStates().test {
        assertIs<Loading>(awaitItem())
        cancelAndIgnoreRemainingEvents()
      }

      assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
    }
    assertEquals(1, goBackCount)
  }

  @Test
  fun descriptionIsSaved() = testLoaded { uiState ->
    uiState.form.descriptionState.setTextAndPlaceCursorAtEnd("New description")
    uiState.onAction(SaveClick)

    assertSaved(savedClimb.copy(description = savedClimb.description.copy(general = "New description")))
    assertEquals(1, goBackCount)
  }

  @Test
  fun saveClickWithoutChangesOnlyGoesBack() {
    climbRepository.writeError = Error.Network

    testLoaded { uiState ->
      uiState.onAction(SaveClick)

      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun savingIsShownUntilSaved() {
    climbRepository.writeDelay = 1.seconds

    testLoaded { uiState ->
      uiState.form.descriptionState.setTextAndPlaceCursorAtEnd("New description")
      uiState.onAction(SaveClick)

      awaitLoaded { it.saving }
      assertEquals(0, goBackCount)

      awaitLoaded { !it.saving }
      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun saveErrorShowsSnackbarAndKeepsEdits() {
    climbRepository.writeError = Error.Network

    testLoaded { uiState ->
      uiState.form.descriptionState.setTextAndPlaceCursorAtEnd("New description")

      snackbarManager.snackbarEvents.test {
        uiState.onAction(SaveClick)

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
      assertEquals("New description", uiState.form.description)
      assertEquals(0, goBackCount)
    }
  }

  @Test
  fun closeClickWithoutChangesGoesBack() = testLoaded { uiState ->
    uiState.onAction(CloseClick)

    assertEquals(1, goBackCount)
  }

  @Test
  fun closeClickWithChangesAsksBeforeDiscarding() = testLoaded { uiState ->
    uiState.form.descriptionState.setTextAndPlaceCursorAtEnd("New description")

    uiState.onAction(CloseClick)
    awaitLoaded { it.showingDiscardDialog }
    assertEquals(0, goBackCount)

    uiState.onAction(DiscardDismissClick)
    awaitLoaded { !it.showingDiscardDialog }
    assertEquals(0, goBackCount)

    uiState.onAction(CloseClick)
    awaitLoaded { it.showingDiscardDialog }
    uiState.onAction(DiscardConfirmClick)
    awaitLoaded { !it.showingDiscardDialog }
    assertEquals(1, goBackCount)
    assertSaved(savedClimb)
  }

  private fun testLoaded(block: suspend ReceiveTurbine<EditClimbDescriptionUiState>.(Loaded) -> Unit) =
    runTest(testDispatcher) {
      uiModel.uiStates().test {
        block(awaitLoaded())
        cancelAndIgnoreRemainingEvents()
      }
    }

  private suspend fun ReceiveTurbine<EditClimbDescriptionUiState>.awaitLoaded(
    predicate: (Loaded) -> Boolean = { true },
  ) = assertIs<Loaded>(awaitState { it is Loaded && predicate(it) })

  private suspend fun assertSaved(expected: Climb) =
    assertEquals(Ok(expected), climbRepository.getClimb(expected.id).first())
}
