package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.github.michaelbull.result.Ok
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Pitch
import io.openbeta.data.climb.Type
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.ExpandPitchClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.PitchGradeChange
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.PitchTypeClick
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
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class EditClimbDescriptionUiModelTest {

  private val firstPitch = pitch(
    id = "first",
    pitchNumber = 1,
  )
  private val secondPitch = pitch(
    id = "second",
    pitchNumber = 2,
  )
  private val savedClimb = climb(pitches = listOf(firstPitch, secondPitch))
  private val sportAndTradPitchClimb = climb(
    id = "sport-and-trad-pitch",
    pitches = listOf(firstPitch.copy(types = listOf(Type.SPORT, Type.TRAD))),
  )

  private val testDispatcher = UnconfinedTestDispatcher()
  private val climbRepository = FakeClimbRepository(listOf(savedClimb, sportAndTradPitchClimb))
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
  fun savedDescriptionAndPitchesAreShown() = testLoaded { uiState ->
    assertEquals(savedClimb.description.general, uiState.form.description)
    assertEquals(savedClimb.pitches, uiState.form.pitches.map { it.toPitch() })
    assertNull(uiState.form.expandedPitch)
    assertFalse(uiState.saving)
  }

  @Test
  fun loadErrorShowsSnackbarAndGoesBack() = runTest(testDispatcher) {
    climbRepository.readError = Error.Network

    snackbarManager.snackbarEvents.test {
      uiModel(savedClimb).uiStates().test {
        assertIs<Loading>(awaitItem())
        cancelAndIgnoreRemainingEvents()
      }

      assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
    }
    assertEquals(1, goBackCount)
  }

  @Test
  fun onlyOnePitchIsExpanded() = testLoaded { uiState ->
    val form = uiState.form

    uiState.onAction(ExpandPitchClick(0))
    assertEquals(form.pitches[0], form.expandedPitch)

    uiState.onAction(ExpandPitchClick(1))
    assertEquals(form.pitches[1], form.expandedPitch)

    uiState.onAction(ExpandPitchClick(1))
    assertNull(form.expandedPitch)
  }

  @Test
  fun editedPitchIsSaved() = testLoaded { uiState ->
    val pitch = uiState.form.pitches.first()
    pitch.lengthState.setTextAndPlaceCursorAtEnd("25")
    pitch.boltCountState.setTextAndPlaceCursorAtEnd("3")
    pitch.descriptionState.setTextAndPlaceCursorAtEnd("Slab")
    uiState.onAction(
      PitchGradeChange(
        index = 0,
        grade = "5.7",
      ),
    )
    uiState.onAction(SaveClick)

    val expectedPitch = firstPitch.copy(
      description = "Slab",
      length = 25,
      boltCount = 3,
      grade = "5.7",
    )
    assertSaved(savedClimb.copy(pitches = listOf(expectedPitch, secondPitch)))
    assertEquals(1, goBackCount)
  }

  @Test
  fun multipleTypesCanBeSelected() = testLoaded { uiState ->
    fun toggle(type: Type) = uiState.onAction(
      PitchTypeClick(
        index = 0,
        type = type,
      ),
    )

    toggle(Type.TRAD)
    toggle(Type.AID)
    assertEquals(listOf(Type.AID, Type.SPORT, Type.TRAD), uiState.form.pitches.first().toPitch().types)

    toggle(Type.SPORT)
    toggle(Type.AID)
    uiState.onAction(SaveClick)

    assertSaved(savedClimb.copy(pitches = listOf(firstPitch.copy(types = listOf(Type.TRAD)), secondPitch)))
  }

  @Test
  fun unselectingAndSelectingTypeIsNotAChange() = testLoaded(sportAndTradPitchClimb) { uiState ->
    val typeClick = PitchTypeClick(
      index = 0,
      type = Type.SPORT,
    )

    uiState.onAction(typeClick)
    assertTrue(uiState.form.hasChanges)

    uiState.onAction(typeClick)
    assertFalse(uiState.form.hasChanges)
  }

  @Test
  fun descriptionIsSavedWithoutChangingPitches() = testLoaded { uiState ->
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

  private fun testLoaded(
    climb: Climb = savedClimb,
    block: suspend ReceiveTurbine<EditClimbDescriptionUiState>.(Loaded) -> Unit,
  ) = runTest(testDispatcher) {
    uiModel(climb).uiStates().test {
      block(awaitLoaded())
      cancelAndIgnoreRemainingEvents()
    }
  }

  private suspend fun ReceiveTurbine<EditClimbDescriptionUiState>.awaitLoaded(
    predicate: (Loaded) -> Boolean = { true },
  ) = assertIs<Loaded>(awaitState { it is Loaded && predicate(it) })

  private suspend fun assertSaved(expected: Climb) =
    assertEquals(Ok(expected), climbRepository.getClimb(expected.id).first())

  private fun uiModel(climb: Climb) = EditClimbDescriptionUiModel(
    navKey = EditClimbDescriptionNavKey(climbId = climb.id),
    navigator = EditClimbDescriptionNavigator(onGoBack = { goBackCount++ }),
    climbRepository = climbRepository,
    snackbarManager = snackbarManager,
  )

  private fun pitch(
    id: String,
    pitchNumber: Int,
  ) = Pitch(
    id = id,
    pitchNumber = pitchNumber,
    description = "Pitch description",
    length = 30,
    boltCount = 4,
    grade = "5.9",
    types = listOf(Type.SPORT),
  )
}
