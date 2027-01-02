package io.openbeta.features.ticklist

import app.cash.turbine.test
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickStyle
import io.openbeta.features.profile.ProfileNavKey
import io.openbeta.features.testfixtures.FakeTickRepository
import io.openbeta.features.testfixtures.FakeUserRepository
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.features.testfixtures.user
import io.openbeta.features.ticklist.TickListUiAction.BackClick
import io.openbeta.features.ticklist.TickListUiAction.OwnTicksFilterClick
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
  private val otherUserTick = tick(
    id = "otherUserTick",
    climbId = "climb",
    userId = "otherUser",
  )
  private val otherClimbTick = tick(
    id = "otherTick",
    climbId = "otherClimb",
  )
  private val loaded = TickListContent.Loaded(
    ticks = listOf(climbTick, otherUserTick),
    ownTicksFilterVisible = false,
    ownTicksFilterSelected = false,
  )

  private val testDispatcher = UnconfinedTestDispatcher()
  private val tickRepository = FakeTickRepository(listOf(climbTick, otherUserTick, otherClimbTick))
  private val userRepository = FakeUserRepository()
  private var goBackCount = 0
  private val profileNavKeys = mutableListOf<ProfileNavKey>()
  private val uiModel = createUiModel(climbId = "climb")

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
  fun ownTicksFilterIsShownWhenSignedIn() = runTest(testDispatcher) {
    userRepository.currentlyLoggedInUser.value = user()

    uiModel.uiStates().test {
      awaitState { it.content == loaded.copy(ownTicksFilterVisible = true) }
    }
  }

  @Test
  fun ownTicksFilterIsHiddenWhenClimbHasNoTicks() = runTest(testDispatcher) {
    userRepository.currentlyLoggedInUser.value = user()

    createUiModel(climbId = "untickedClimb").uiStates().test {
      awaitState { it.content == loaded.copy(ticks = emptyList()) }
    }
  }

  @Test
  fun ownTicksFilterClickTogglesOwnTicks() = runTest(testDispatcher) {
    userRepository.currentlyLoggedInUser.value = user()
    val unfiltered = loaded.copy(ownTicksFilterVisible = true)
    val filtered = TickListContent.Loaded(
      ticks = listOf(climbTick),
      ownTicksFilterVisible = true,
      ownTicksFilterSelected = true,
    )

    uiModel.uiStates().test {
      awaitState { it.content == unfiltered }.onAction(OwnTicksFilterClick)
      awaitState { it.content == filtered }.onAction(OwnTicksFilterClick)
      awaitState { it.content == unfiltered }
    }
  }

  @Test
  fun signingOutShowsAllTicks() = runTest(testDispatcher) {
    userRepository.currentlyLoggedInUser.value = user()

    uiModel.uiStates().test {
      awaitState { it.content == loaded.copy(ownTicksFilterVisible = true) }.onAction(OwnTicksFilterClick)
      awaitState { (it.content as? TickListContent.Loaded)?.ownTicksFilterSelected == true }

      userRepository.currentlyLoggedInUser.value = null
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

  private fun createUiModel(climbId: String) = TickListUiModel(
    navKey = TickListNavKey(climbId = climbId),
    navigator = TickListNavigator(
      onGoBack = { goBackCount++ },
      onGoToProfile = { profileNavKeys += it },
    ),
    tickRepository = tickRepository,
    userRepository = userRepository,
  )

  private fun tick(
    id: String,
    climbId: String,
    userId: String = "user",
  ) = Tick(
    id = id,
    climbId = climbId,
    isBoulder = false,
    userId = userId,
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
