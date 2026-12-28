package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.github.michaelbull.result.Ok
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Type
import io.openbeta.data.settings.LengthUnit
import io.openbeta.features.climb.edit.EditClimbUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbUiAction.GradeChange
import io.openbeta.features.climb.edit.EditClimbUiAction.SaveClick
import io.openbeta.features.climb.edit.EditClimbUiAction.TypeClick
import io.openbeta.features.climb.edit.EditClimbUiState.Loaded
import io.openbeta.features.testfixtures.FakeClimbRepository
import io.openbeta.features.testfixtures.FakeSettingsRepository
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

class EditClimbUiModelTest {

  private val savedClimb = climb(
    length = 25,
    boltCount = 8,
  )
  private val climbWithoutOptionals = climb(
    id = "no-optionals",
    grade = null,
  )
  private val climbWithUnknownGrade = climb(
    id = "unknown-grade",
    grade = "Easy 5th",
  )

  private val testDispatcher = UnconfinedTestDispatcher()
  private val climbRepository = FakeClimbRepository(
    listOf(savedClimb, climbWithoutOptionals, climbWithUnknownGrade),
  )
  private val settingsRepository = FakeSettingsRepository()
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
    assertEquals(savedClimb.types, uiState.form.types)
    assertEquals(savedClimb.grade, uiState.form.grade)
    assertEquals("25", uiState.form.heightState.text.toString())
    assertEquals("8", uiState.form.boltCountState.text.toString())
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
    uiState.form.heightState.setTextAndPlaceCursorAtEnd("40")
    uiState.form.boltCountState.setTextAndPlaceCursorAtEnd("0")
    uiState.onAction(TypeClick(Type.TRAD))
    uiState.onAction(GradeChange("5.10a"))
    uiState.onAction(SaveClick)

    assertEquals(1, goBackCount)
    assertSaved(
      savedClimb.copy(
        name = "New name",
        types = listOf(Type.SPORT, Type.TRAD),
        grade = "5.10a",
        length = 40,
        boltCount = 0,
      ),
    )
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
  fun saveClickWithoutTypesShowsErrorsWithoutSaving() = testLoaded { uiState ->
    uiState.onAction(TypeClick(Type.SPORT))
    assertFalse(uiState.form.areTypesValid)
    uiState.onAction(SaveClick)

    awaitLoaded { it.showingErrors }
    assertEquals(0, goBackCount)
    assertSaved(savedClimb)
  }

  @Test
  fun saveClickWithoutSavedHeightShowsErrorsWithoutSaving() = testLoaded { uiState ->
    uiState.form.heightState.setTextAndPlaceCursorAtEnd("0")
    assertFalse(uiState.form.isHeightValid)

    uiState.form.heightState.clearText()
    assertFalse(uiState.form.isHeightValid)
    uiState.onAction(SaveClick)

    awaitLoaded { it.showingErrors }
    assertEquals(0, goBackCount)
    assertSaved(savedClimb)
  }

  @Test
  fun saveClickWithoutSavedBoltCountShowsErrorsWithoutSaving() = testLoaded { uiState ->
    uiState.form.boltCountState.clearText()
    assertFalse(uiState.form.isBoltCountValid)
    uiState.onAction(SaveClick)

    awaitLoaded { it.showingErrors }
    assertEquals(0, goBackCount)
    assertSaved(savedClimb)
  }

  @Test
  fun heightIsEditedInPreferredUnit() {
    settingsRepository.lengthUnit.value = LengthUnit.Imperial

    testLoaded { uiState ->
      assertEquals("80", uiState.form.heightState.text.toString())

      uiState.form.heightState.setTextAndPlaceCursorAtEnd("100")
      uiState.onAction(SaveClick)

      assertSaved(savedClimb.copy(length = 30))
    }
  }

  @Test
  fun untouchedHeightIsNotSaved() {
    settingsRepository.lengthUnit.value = LengthUnit.Imperial

    testLoaded { uiState ->
      uiState.form.nameState.setTextAndPlaceCursorAtEnd("New name")
      assertNull(uiState.form.newHeight)
      uiState.onAction(SaveClick)

      assertSaved(savedClimb.copy(name = "New name"))
    }
  }

  @Test
  fun switchingToBoulderRequiresNewGrade() = testLoaded { uiState ->
    val form = uiState.form
    uiState.onAction(TypeClick(Type.SPORT))
    uiState.onAction(TypeClick(Type.BOULDERING))

    assertNull(form.grade)
    assertTrue("V5" in form.grades)
    assertFalse("5.9" in form.grades)
    assertFalse(form.isGradeValid)
    uiState.onAction(SaveClick)
    awaitLoaded { it.showingErrors }
    assertSaved(savedClimb)

    uiState.onAction(GradeChange("V5"))
    assertTrue(form.isGradeValid)
    uiState.onAction(SaveClick)
    assertSaved(
      savedClimb.copy(
        types = listOf(Type.BOULDERING),
        grade = "V5",
      ),
    )
  }

  @Test
  fun switchingBackFromBoulderRestoresSavedGrade() = testLoaded { uiState ->
    uiState.onAction(TypeClick(Type.BOULDERING))
    uiState.onAction(TypeClick(Type.BOULDERING))

    assertEquals(savedClimb.grade, uiState.form.grade)
    assertFalse(uiState.form.hasChanges)
  }

  @Test
  fun savedGradeOutsideOfScaleCanBeSelected() = testLoaded(climbWithUnknownGrade) { uiState ->
    assertEquals("Easy 5th", uiState.form.grades.first())
  }

  @Test
  fun missingHeightDefaultsToZero() = testLoaded(climbWithoutOptionals) { uiState ->
    val form = uiState.form
    assertEquals("0", form.heightState.text.toString())
    assertFalse(form.hasChanges)

    form.heightState.clearText()
    assertTrue(form.isHeightValid)
    assertFalse(form.hasChanges)
  }

  @Test
  fun missingDetailsAreOptional() = testLoaded(climbWithoutOptionals) { uiState ->
    uiState.form.nameState.setTextAndPlaceCursorAtEnd("New name")
    uiState.onAction(SaveClick)

    assertSaved(climbWithoutOptionals.copy(name = "New name"))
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
    settingsRepository = settingsRepository,
    snackbarManager = snackbarManager,
  )
}
