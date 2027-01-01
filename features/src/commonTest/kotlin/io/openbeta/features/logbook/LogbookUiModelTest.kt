package io.openbeta.features.logbook

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.tick.TickStats
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.logbook.LogbookUiAction.BackClick
import io.openbeta.features.logbook.LogbookUiAction.DeleteTick
import io.openbeta.features.logbook.LogbookUiAction.EditTickClick
import io.openbeta.features.logbook.LogbookUiAction.TickClick
import io.openbeta.features.testfixtures.FakeTickRepository
import io.openbeta.features.testfixtures.FakeUserRepository
import io.openbeta.features.testfixtures.tick
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.features.testfixtures.user
import io.openbeta.features.tick.TickNavKey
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
import openbeta.features.generated.resources.common_undo_button_label
import openbeta.features.generated.resources.logbook_screen_no_climb_found_error_message
import openbeta.features.generated.resources.logbook_screen_tick_deleted_message
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LogbookUiModelTest {

  private val tick = tick()

  private val testDispatcher = UnconfinedTestDispatcher()
  private val tickRepository = FakeTickRepository()
  private val userRepository = FakeUserRepository()
  private val snackbarManager = SnackbarManager()
  private var goBackCount = 0
  private val climbNavKeys = mutableListOf<ClimbNavKey>()
  private val tickNavKeys = mutableListOf<TickNavKey>()
  private val uiModel = LogbookUiModel(
    navKey = LogbookNavKey(
      userId = "user",
      username = "username",
    ),
    navigator = LogbookNavigator(
      onGoBack = { goBackCount++ },
      onGoToClimb = { climbNavKeys += it },
      onGoToTick = { tickNavKeys += it },
    ),
    tickRepository = tickRepository,
    userRepository = userRepository,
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
  fun ticksForUserAreShown() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val uiState = awaitItem()

      assertEquals("username", uiState.username)
      assertFalse(uiState.isCurrentUser)
      assertEquals(listOf("user"), tickRepository.requestedUserIds)
    }
  }

  @Test
  fun tickStatsAreKeptWhenReloadingFails() = runTest(testDispatcher) {
    val stats = TickStats(
      totalTicks = 3,
      firstTickDate = LocalDate(2026, 12, 10),
      climbingDays = 2,
      longestStreak = 2,
    )

    uiModel.uiStates().test {
      assertNull(awaitItem().tickStats)

      tickRepository.tickStats.emit(Ok(stats))
      assertEquals(stats, awaitItem().tickStats)

      tickRepository.tickStats.emit(Err(Error.Network))
      expectNoEvents()
    }
  }

  @Test
  fun logbookOfSignedInUserIsMarkedAsCurrentUser() = runTest(testDispatcher) {
    userRepository.currentlyLoggedInUser.value = user("user")

    uiModel.uiStates().test {
      assertTrue(awaitItem().isCurrentUser)
    }
  }

  @Test
  fun backClickGoesBack() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(BackClick)

      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun tickClickGoesToClimb() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(TickClick(tick))

      assertEquals(
        listOf(
          ClimbNavKey(
            id = "climb",
            name = tick.name,
            path = tick.path,
          ),
        ),
        climbNavKeys,
      )
    }
  }

  @Test
  fun tickClickWithoutClimbShowsSnackbar() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(TickClick(tick.copy(climbId = null)))

        assertEquals(SnackbarEvent(Res.string.logbook_screen_no_climb_found_error_message), awaitItem())
      }
      assertEquals(emptyList(), climbNavKeys)
    }
  }

  @Test
  fun editTickClickGoesToTick() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(EditTickClick(tick))

      assertEquals(
        listOf(
          TickNavKey(
            isEditing = true,
            tickId = tick.id,
            date = tick.dateClimbed,
            climbId = tick.climbId,
            climbName = tick.name,
            climbGrade = tick.grade,
            isBoulder = tick.isBoulder,
            style = tick.style,
            attemptType = tick.attemptType,
            notes = tick.notes,
          ),
        ),
        tickNavKeys,
      )
    }
  }

  @Test
  fun deleteTickCanBeUndone() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(DeleteTick(tick))

        val snackbarEvent = awaitItem()
        val undoAction = checkNotNull(snackbarEvent.action)
        assertEquals(Res.string.logbook_screen_tick_deleted_message, snackbarEvent.message)
        assertEquals(Res.string.common_undo_button_label, undoAction.label)
        assertEquals(listOf(tick.id), tickRepository.scheduledDeletions)

        undoAction.onActionClick()
        assertEquals(emptyList(), tickRepository.scheduledDeletions)
      }
    }
  }
}
