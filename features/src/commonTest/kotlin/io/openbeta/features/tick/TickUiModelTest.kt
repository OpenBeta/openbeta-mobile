package io.openbeta.features.tick

import app.cash.turbine.test
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.BoulderingAttemptTypes
import io.openbeta.data.tick.RopedAttemptTypes
import io.openbeta.data.tick.TickStyle
import io.openbeta.data.tick.TickUpdate
import io.openbeta.features.testfixtures.FakeTickRepository
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.features.tick.TickUiAction.AttemptTypeChange
import io.openbeta.features.tick.TickUiAction.CloseClick
import io.openbeta.features.tick.TickUiAction.DateClick
import io.openbeta.features.tick.TickUiAction.DatePickerDismiss
import io.openbeta.features.tick.TickUiAction.DateSelected
import io.openbeta.features.tick.TickUiAction.DiscardConfirmClick
import io.openbeta.features.tick.TickUiAction.DiscardDismissClick
import io.openbeta.features.tick.TickUiAction.GradeChange
import io.openbeta.features.tick.TickUiAction.NotesChange
import io.openbeta.features.tick.TickUiAction.SaveClick
import io.openbeta.features.tick.TickUiAction.StyleChange
import io.openbeta.notification.snackbar.SnackbarEvent
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.tick_dialog_recorded_success_message
import openbeta.features.generated.resources.tick_dialog_updated_success_message
import org.jetbrains.compose.resources.StringResource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds

class TickUiModelTest {

  private val ropedNavKey = TickNavKey(
    isEditing = false,
    date = 1,
    climbId = "climb",
    climbName = "Climb",
    climbGrade = "5.9",
    isBoulder = false,
  )
  private val boulderNavKey = ropedNavKey.copy(
    climbGrade = "V3",
    isBoulder = true,
  )
  private val editNavKey = ropedNavKey.copy(
    isEditing = true,
    tickId = "tick",
    style = TickStyle.Lead,
    attemptType = AttemptType.Onsight,
    notes = "Notes",
  )

  private val testDispatcher = UnconfinedTestDispatcher()
  private val tickRepository = FakeTickRepository()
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
  fun newRopedTickIsShown() = runTest(testDispatcher) {
    uiModel(ropedNavKey).uiStates().test {
      val uiState = awaitItem()

      assertEquals(
        TickUiState(
          editing = false,
          date = 1,
          grades = YdsGrade.entries.map { it.displayName },
          selectedGrade = "5.9",
          styleVisible = true,
          attemptTypeVisible = false,
          attemptTypes = RopedAttemptTypes,
          onAction = uiState.onAction,
        ),
        uiState,
      )
    }
  }

  @Test
  fun newBoulderTickIsShown() = runTest(testDispatcher) {
    uiModel(boulderNavKey).uiStates().test {
      val uiState = awaitItem()

      assertEquals(
        TickUiState(
          editing = false,
          date = 1,
          grades = VScaleGrade.entries.map { it.displayName },
          selectedGrade = "V3",
          selectedStyle = TickStyle.Boulder,
          attemptTypeVisible = true,
          attemptTypes = BoulderingAttemptTypes,
          onAction = uiState.onAction,
        ),
        uiState,
      )
    }
  }

  @Test
  fun existingTickIsShown() = runTest(testDispatcher) {
    uiModel(editNavKey).uiStates().test {
      val uiState = awaitItem()

      assertTrue(uiState.editing)
      assertEquals(TickStyle.Lead, uiState.selectedStyle)
      assertTrue(uiState.attemptTypeVisible)
      assertEquals(AttemptType.Onsight, uiState.attemptType)
      assertEquals("Notes", uiState.notes)
    }
  }

  @Test
  fun gradeChangeChangesGrade() = runTest(testDispatcher) {
    uiModel(ropedNavKey).uiStates().test {
      awaitItem().onAction(GradeChange("5.10a"))

      assertEquals("5.10a", awaitItem().selectedGrade)
    }
  }

  @Test
  fun styleChangeChangesStyleAndClearsAttemptType() = runTest(testDispatcher) {
    uiModel(editNavKey).uiStates().test {
      awaitItem().onAction(StyleChange(TickStyle.TopRope))

      val uiState = awaitState { it.selectedStyle == TickStyle.TopRope && it.attemptType == null }
      assertFalse(uiState.attemptTypeVisible)
    }
  }

  @Test
  fun attemptTypeIsVisibleForLead() = runTest(testDispatcher) {
    uiModel(ropedNavKey).uiStates().test {
      awaitItem().onAction(StyleChange(TickStyle.Lead))

      assertTrue(awaitItem().attemptTypeVisible)
    }
  }

  @Test
  fun attemptTypeChangeChangesAttemptType() = runTest(testDispatcher) {
    uiModel(editNavKey).uiStates().test {
      awaitItem().onAction(AttemptTypeChange(AttemptType.Flash))

      assertEquals(AttemptType.Flash, awaitItem().attemptType)
    }
  }

  @Test
  fun notesChangeChangesNotes() = runTest(testDispatcher) {
    uiModel(ropedNavKey).uiStates().test {
      awaitItem().onAction(NotesChange("Notes"))

      assertEquals("Notes", awaitItem().notes)
    }
  }

  @Test
  fun selectingDateChangesDateAndHidesDatePicker() = runTest(testDispatcher) {
    uiModel(ropedNavKey).uiStates().test {
      awaitItem().onAction(DateClick)
      val datePickerState = awaitItem()
      assertTrue(datePickerState.showingDatePicker)

      datePickerState.onAction(DateSelected(2))
      awaitState { it.date == 2L && !it.showingDatePicker }
    }
  }

  @Test
  fun datePickerDismissKeepsDate() = runTest(testDispatcher) {
    uiModel(ropedNavKey).uiStates().test {
      awaitItem().onAction(DateClick)
      awaitItem().onAction(DatePickerDismiss)

      val uiState = awaitItem()
      assertEquals(1, uiState.date)
      assertFalse(uiState.showingDatePicker)
    }
  }

  @Test
  fun closeClickWithoutChangesGoesBack() = runTest(testDispatcher) {
    uiModel(boulderNavKey).uiStates().test {
      val uiState = awaitItem()
      assertFalse(uiState.hasChanges)
      uiState.onAction(CloseClick)

      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun selectingTheSameDayIsNotAChange() = runTest(testDispatcher) {
    uiModel(ropedNavKey).uiStates().test {
      awaitItem().onAction(DateSelected(2))

      assertFalse(awaitState { it.date == 2L }.hasChanges)
    }
  }

  @Test
  fun selectingAnotherDayIsAChange() = runTest(testDispatcher) {
    uiModel(ropedNavKey).uiStates().test {
      awaitItem().onAction(DateSelected(2.days.inWholeMilliseconds))

      awaitState { it.hasChanges }
    }
  }

  @Test
  fun discardConfirmClickGoesBackWithoutSaving() = runTest(testDispatcher) {
    uiModel(ropedNavKey).uiStates().test {
      awaitItem().onAction(NotesChange("Notes"))
      awaitState { it.hasChanges }.onAction(CloseClick)

      val uiState = awaitState { it.showingDiscardDialog }
      assertEquals(0, goBackCount)

      uiState.onAction(DiscardConfirmClick)
      awaitState { !it.showingDiscardDialog }
      assertEquals(1, goBackCount)
      assertEquals(emptyList(), tickRepository.addedTicks)
    }
  }

  @Test
  fun discardDismissClickKeepsEditing() = runTest(testDispatcher) {
    uiModel(ropedNavKey).uiStates().test {
      awaitItem().onAction(NotesChange("Notes"))
      awaitState { it.hasChanges }.onAction(CloseClick)
      awaitState { it.showingDiscardDialog }.onAction(DiscardDismissClick)

      assertEquals("Notes", awaitState { !it.showingDiscardDialog }.notes)
      assertEquals(0, goBackCount)
    }
  }

  @Test
  fun saveClickAddsNewTickAndGoesBack() = runTest(testDispatcher) {
    uiModel(ropedNavKey).uiStates().test {
      awaitItem().onAction(NotesChange("Notes"))
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(SaveClick)

        assertEquals(SnackbarEvent(Res.string.tick_dialog_recorded_success_message), awaitItem())
      }
      assertEquals(
        listOf(
          TickUpdate(
            climbId = "climb",
            climbName = "Climb",
            dateClimbed = 1,
            grade = "5.9",
            style = null,
            attemptType = null,
            notes = "Notes",
          ),
        ),
        tickRepository.addedTicks,
      )
      assertEquals(1, goBackCount)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun saveClickUpdatesExistingTickAndGoesBack() = runTest(testDispatcher) {
    uiModel(editNavKey).uiStates().test {
      awaitItem().onAction(GradeChange("5.10a"))
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(SaveClick)

        assertEquals(SnackbarEvent(Res.string.tick_dialog_updated_success_message), awaitItem())
      }
      assertEquals(
        listOf(
          TickUpdate(
            tickId = "tick",
            climbId = "climb",
            climbName = "Climb",
            dateClimbed = 1,
            grade = "5.10a",
            style = TickStyle.Lead,
            attemptType = AttemptType.Onsight,
            notes = "Notes",
          ),
        ),
        tickRepository.updatedTicks,
      )
      assertEquals(1, goBackCount)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun loadingIsShownUntilSaveFails() = runTest(testDispatcher) {
    tickRepository.writeDelay = 1.seconds
    tickRepository.writeError = Error.Network

    uiModel(ropedNavKey).uiStates().test {
      awaitItem().onAction(SaveClick)

      awaitState { it.loading }
      awaitState { !it.loading }
      assertEquals(0, goBackCount)
    }
  }

  @Test
  fun networkErrorShowsNetworkErrorSnackbar() = assertSnackbarAfterSaveError(
    error = Error.Network,
    message = Res.string.common_network_error_message,
  )

  @Test
  fun otherErrorShowsGenericErrorSnackbar() = assertSnackbarAfterSaveError(
    error = Error.HttpError.ServerError,
    message = Res.string.common_generic_error_message,
  )

  private fun assertSnackbarAfterSaveError(
    error: Error,
    message: StringResource,
  ) = runTest(testDispatcher) {
    tickRepository.writeError = error

    uiModel(ropedNavKey).uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(SaveClick)

        assertEquals(SnackbarEvent(message), awaitItem())
      }
      cancelAndIgnoreRemainingEvents()
    }
  }

  private fun uiModel(navKey: TickNavKey) = TickUiModel(
    navKey = navKey,
    navigator = TickNavigator(onGoBack = { goBackCount++ }),
    tickRepository = tickRepository,
    snackbarManager = snackbarManager,
  )
}
