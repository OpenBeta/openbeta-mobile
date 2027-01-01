package io.openbeta.features.ticklist

import app.cash.turbine.test
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickStyle
import io.openbeta.features.profile.ProfileNavKey
import io.openbeta.features.testfixtures.FakeTickRepository
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.features.ticklist.TickListUiAction.BackClick
import io.openbeta.features.ticklist.TickListUiAction.RetryClick
import io.openbeta.features.ticklist.TickListUiAction.UserClick
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class TickListUiModelTest {

  private val climbTick = tick(
    id = "tick",
    climbId = "climb",
  )
  private val otherClimbTick = tick(
    id = "otherTick",
    climbId = "otherClimb",
  )
  private val loaded = TickListContent.Loaded(ticks = listOf(climbTick))

  private val testDispatcher = UnconfinedTestDispatcher()
  private val tickRepository = FakeTickRepository(listOf(climbTick, otherClimbTick))
  private var goBackCount = 0
  private val profileNavKeys = mutableListOf<ProfileNavKey>()
  private val uiModel = TickListUiModel(
    navKey = TickListNavKey(climbId = "climb"),
    navigator = TickListNavigator(
      onGoBack = { goBackCount++ },
      onGoToProfile = { profileNavKeys += it },
    ),
    tickRepository = tickRepository,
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
  fun ticksForClimbAreLoadedAfterLoading() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertEquals(TickListContent.Loading, awaitItem().content)
      assertEquals(loaded, awaitItem().content)
      expectNoEvents()
    }
  }

  @Test
  fun networkErrorShowsNetworkError() = runTest(testDispatcher) {
    tickRepository.readError = Error.Network

    uiModel.uiStates().test {
      assertEquals(TickListContent.Loading, awaitItem().content)
      assertEquals(TickListContent.NetworkError, awaitItem().content)
      expectNoEvents()
    }
  }

  @Test
  fun otherErrorShowsUnknownError() = runTest(testDispatcher) {
    tickRepository.readError = Error.HttpError.ServerError

    uiModel.uiStates().test {
      assertEquals(TickListContent.Loading, awaitItem().content)
      assertEquals(TickListContent.UnknownError, awaitItem().content)
      expectNoEvents()
    }
  }

  @Test
  fun retryClickReloadsTicks() = runTest(testDispatcher) {
    tickRepository.readError = Error.Network

    uiModel.uiStates().test {
      val errorState = awaitState { it.content == TickListContent.NetworkError }

      tickRepository.readError = null
      expectNoEvents()

      errorState.onAction(RetryClick)
      awaitState { it.content == loaded }
    }
  }

  @Test
  fun backClickGoesBack() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitState { it.content == loaded }.onAction(BackClick)

      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun userClickGoesToProfile() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitState { it.content == loaded }.onAction(UserClick(climbTick))

      assertEquals(
        listOf(
          ProfileNavKey(
            userId = "user",
            name = "User",
            username = "username",
            profileImage = "https://avatar",
          ),
        ),
        profileNavKeys,
      )
    }
  }

  private fun tick(
    id: String,
    climbId: String,
  ) = Tick(
    id = id,
    climbId = climbId,
    isBoulder = false,
    userId = "user",
    userDisplayName = "User",
    username = "username",
    userAvatar = "https://avatar",
    name = "Climb",
    path = listOf("USA", "Colorado"),
    dateClimbed = 0,
    grade = "5.9",
    style = TickStyle.Lead,
    attemptType = AttemptType.Onsight,
    notes = "",
  )
}
