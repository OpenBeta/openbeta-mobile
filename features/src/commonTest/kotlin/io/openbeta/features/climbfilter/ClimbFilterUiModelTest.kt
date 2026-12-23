package io.openbeta.features.climbfilter

import app.cash.turbine.test
import io.openbeta.data.climbfilter.ClimbFilter
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import io.openbeta.features.climbfilter.ClimbFilterUiAction.ApplyClick
import io.openbeta.features.climbfilter.ClimbFilterUiAction.CancelClick
import io.openbeta.features.climbfilter.ClimbFilterUiAction.ClearClick
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MaxBoulderGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MaxRopeGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MinBoulderGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MinRopeGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.PitchSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.TypeSelect
import io.openbeta.features.testfixtures.FakeClimbFilterRepository
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.notification.snackbar.SnackbarEvent
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_filter_sheet_apply_error_message
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ClimbFilterUiModelTest {

  private val savedFilter = ClimbFilter(
    id = "filter",
    minRopeGrade = YdsGrade.FIVE_NINE,
    maxRopeGrade = YdsGrade.FIVE_ELEVEN,
    minBoulderGrade = VScaleGrade.V_THREE,
    maxBoulderGrade = VScaleGrade.V_FIVE,
    type = ClimbFilter.Type.SPORT,
    pitches = ClimbFilter.Pitch.TWO,
  )

  private val testDispatcher = UnconfinedTestDispatcher()
  private val climbFilterRepository = FakeClimbFilterRepository().apply { climbFilter.value = savedFilter }
  private val snackbarManager = SnackbarManager()
  private var goBackCount = 0
  private val uiModel = ClimbFilterUiModel(
    navKey = ClimbFilterNavKey(isBoulderingArea = true),
    navigator = ClimbFilterNavigator(onGoBack = { goBackCount++ }),
    climbFilterRepository = climbFilterRepository,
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
  fun savedFilterIsShown() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val uiState = awaitItem()

      assertEquals(savedFilter, uiState.climbFilter)
      assertTrue(uiState.isBoulderingArea)
    }
  }

  @Test
  fun typeSelectChangesType() = assertFilterAfter(
    action = TypeSelect(ClimbFilter.Type.TRAD.ordinal),
    expected = savedFilter.copy(type = ClimbFilter.Type.TRAD),
  )

  @Test
  fun pitchSelectChangesPitches() = assertFilterAfter(
    action = PitchSelect(ClimbFilter.Pitch.FOUR.ordinal),
    expected = savedFilter.copy(pitches = ClimbFilter.Pitch.FOUR),
  )

  @Test
  fun minRopeGradeSelectChangesMinRopeGrade() = assertFilterAfter(
    action = MinRopeGradeSelect(YdsGrade.FIVE_TEN),
    expected = savedFilter.copy(minRopeGrade = YdsGrade.FIVE_TEN),
  )

  @Test
  fun maxRopeGradeSelectChangesMaxRopeGrade() = assertFilterAfter(
    action = MaxRopeGradeSelect(YdsGrade.FIVE_TEN),
    expected = savedFilter.copy(maxRopeGrade = YdsGrade.FIVE_TEN),
  )

  @Test
  fun minBoulderGradeSelectChangesMinBoulderGrade() = assertFilterAfter(
    action = MinBoulderGradeSelect(VScaleGrade.V_TWO),
    expected = savedFilter.copy(minBoulderGrade = VScaleGrade.V_TWO),
  )

  @Test
  fun maxBoulderGradeSelectChangesMaxBoulderGrade() = assertFilterAfter(
    action = MaxBoulderGradeSelect(VScaleGrade.V_EIGHT),
    expected = savedFilter.copy(maxBoulderGrade = VScaleGrade.V_EIGHT),
  )

  @Test
  fun clearClickResetsFilterWithoutSaving() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(ClearClick)

      val climbFilter = awaitItem().climbFilter
      assertEquals(ClimbFilter(id = climbFilter.id), climbFilter)
      assertEquals(savedFilter, climbFilterRepository.climbFilter.value)
    }
  }

  @Test
  fun applyClickSavesFilterAndGoesBack() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(TypeSelect(ClimbFilter.Type.TRAD.ordinal))
      awaitItem().onAction(ApplyClick)

      assertEquals(savedFilter.copy(type = ClimbFilter.Type.TRAD), climbFilterRepository.climbFilter.value)
      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun applyErrorShowsSnackbarAndStaysOpen() = runTest(testDispatcher) {
    climbFilterRepository.writeError = Error.DbError.WriteError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(ApplyClick)

        assertEquals(SnackbarEvent(Res.string.climb_filter_sheet_apply_error_message), awaitItem())
      }
      assertEquals(0, goBackCount)
    }
  }

  @Test
  fun cancelClickGoesBackWithoutSaving() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(TypeSelect(ClimbFilter.Type.TRAD.ordinal))
      awaitItem().onAction(CancelClick)

      assertEquals(savedFilter, climbFilterRepository.climbFilter.value)
      assertEquals(1, goBackCount)
    }
  }

  private fun assertFilterAfter(
    action: ClimbFilterUiAction,
    expected: ClimbFilter,
  ) = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(action)

      assertEquals(expected, awaitItem().climbFilter)
    }
  }
}
