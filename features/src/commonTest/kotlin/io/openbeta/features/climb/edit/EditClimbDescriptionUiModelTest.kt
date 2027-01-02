package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.github.michaelbull.result.Ok
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Pitch
import io.openbeta.data.climb.Type
import io.openbeta.data.settings.LengthUnit
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.AddPitchClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DeletePitchClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.ExpandPitchClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.PitchGradeChange
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.PitchTypeClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.SaveClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.TabClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiState.Loaded
import io.openbeta.features.climb.edit.EditClimbDescriptionUiState.Loading
import io.openbeta.features.common.EditorTab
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
import openbeta.features.generated.resources.edit_climb_description_pitch_deleted_message
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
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
  private val shortPitch = firstPitch.copy(length = 25)
  private val shortPitchClimb = climb(
    id = "short-pitch",
    pitches = listOf(shortPitch),
  )
  private val boulder = climb(
    id = "boulder",
    types = listOf(Type.BOULDERING),
  )
  private val topRopeClimb = climb(
    id = "top-rope",
    types = listOf(Type.TR, Type.TRAD),
  )

  private val testDispatcher = UnconfinedTestDispatcher()
  private val climbRepository = FakeClimbRepository(
    listOf(savedClimb, sportAndTradPitchClimb, shortPitchClimb, boulder, topRopeClimb),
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
  fun savedDescriptionAndPitchesAreShown() = testLoaded { uiState ->
    assertEquals(savedClimb.description.general, uiState.form.description)
    assertEquals(savedClimb.pitches, uiState.form.pitches.map { it.toPitch() })
    assertTrue(uiState.form.canEditPitches)
    assertNull(uiState.form.expandedPitch)
    assertFalse(uiState.saving)
  }

  @Test
  fun pitchesOfBouldersCannotBeEdited() = testLoaded(boulder) { uiState ->
    assertFalse(uiState.form.canEditPitches)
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
  fun tabClickSwitchesTabAndKeepsEdits() = testLoaded { uiState ->
    assertEquals(EditorTab.Edit, uiState.selectedTab)
    uiState.form.descriptionState.setTextAndPlaceCursorAtEnd("New description")

    uiState.onAction(TabClick(EditorTab.Preview))
    awaitLoaded { it.selectedTab == EditorTab.Preview }

    uiState.onAction(TabClick(EditorTab.Edit))
    val editState = awaitLoaded { it.selectedTab == EditorTab.Edit }
    assertEquals("New description", editState.form.description)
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
  fun lengthEnteredInFeetIsSavedInMeters() {
    settingsRepository.lengthUnit.value = LengthUnit.Imperial

    testLoaded { uiState ->
      val pitch = uiState.form.pitches.first()
      assertEquals("100", pitch.lengthState.text.toString())

      pitch.lengthState.setTextAndPlaceCursorAtEnd("81")
      uiState.onAction(SaveClick)

      assertSaved(savedClimb.copy(pitches = listOf(firstPitch.copy(length = 25), secondPitch)))
    }
  }

  @Test
  fun uneditedLengthShownInFeetIsNotChanged() {
    settingsRepository.lengthUnit.value = LengthUnit.Imperial

    testLoaded(shortPitchClimb) { uiState ->
      val pitch = uiState.form.pitches.single()
      assertEquals("80", pitch.lengthState.text.toString())
      assertFalse(uiState.form.hasChanges)

      pitch.descriptionState.setTextAndPlaceCursorAtEnd("Slab")
      uiState.onAction(SaveClick)

      assertSaved(shortPitchClimb.copy(pitches = listOf(shortPitch.copy(description = "Slab"))))
    }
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
  fun addedPitchIsExpandedAndSaved() = testLoaded { uiState ->
    uiState.onAction(AddPitchClick)

    val addedPitch = uiState.form.pitches.last()
    assertEquals(addedPitch, uiState.form.expandedPitch)

    addedPitch.descriptionState.setTextAndPlaceCursorAtEnd("Slab")
    uiState.onAction(SaveClick)

    val expectedPitch = Pitch(
      id = "new-pitch-2",
      pitchNumber = 3,
      description = "Slab",
      length = null,
      boltCount = null,
      grade = savedClimb.grade,
      types = savedClimb.types,
    )
    assertSaved(savedClimb.copy(pitches = savedClimb.pitches + expectedPitch))
    assertEquals(1, goBackCount)
  }

  @Test
  fun addedPitchInheritsGradeAndPitchTypes() = testLoaded(topRopeClimb) { uiState ->
    uiState.onAction(AddPitchClick)

    val addedPitch = uiState.form.pitches.single()
    assertEquals(topRopeClimb.grade, addedPitch.grade)
    assertEquals(listOf(Type.TRAD), addedPitch.types)
    assertFalse(Type.TR in addedPitch.availableTypes)
  }

  @Test
  fun addingAndDeletingPitchIsNotAChange() = testLoaded { uiState ->
    uiState.onAction(AddPitchClick)
    assertTrue(uiState.form.hasChanges)

    uiState.onAction(DeletePitchClick(2))
    assertFalse(uiState.form.hasChanges)
  }

  @Test
  fun deletedPitchCanBeRestored() = testLoaded { uiState ->
    val form = uiState.form
    val (first, second) = form.pitches

    snackbarManager.snackbarEvents.test {
      uiState.onAction(DeletePitchClick(0))
      assertEquals(listOf(second), form.pitches)
      assertTrue(form.hasChanges)

      val snackbar = awaitItem()
      assertEquals(Res.string.edit_climb_description_pitch_deleted_message, snackbar.message)

      assertNotNull(snackbar.action).onActionClick()
      assertEquals(listOf(first, second), form.pitches)
      assertFalse(form.hasChanges)
    }
  }

  @Test
  fun remainingPitchesAreRenumberedWhenSaved() = testLoaded { uiState ->
    uiState.onAction(DeletePitchClick(0))
    uiState.onAction(SaveClick)

    assertSaved(savedClimb.copy(pitches = listOf(secondPitch.copy(pitchNumber = 1))))
  }

  @Test
  fun deletingEveryPitchIsSaved() = testLoaded { uiState ->
    uiState.onAction(DeletePitchClick(1))
    uiState.onAction(DeletePitchClick(0))
    uiState.onAction(SaveClick)

    assertSaved(savedClimb.copy(pitches = emptyList()))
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
    settingsRepository = settingsRepository,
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
