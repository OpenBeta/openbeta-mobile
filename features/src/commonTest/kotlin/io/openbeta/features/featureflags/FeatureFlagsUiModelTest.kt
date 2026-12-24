package io.openbeta.features.featureflags

import app.cash.turbine.test
import io.openbeta.features.featureflags.FeatureFlagsUiAction.BackClick
import io.openbeta.features.testfixtures.FakeFeatureFlagRepository
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.notification.snackbar.SnackbarManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class FeatureFlagsUiModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val featureFlagRepository = FakeFeatureFlagRepository()
  private var goBackCount = 0
  private val uiModel = FeatureFlagsUiModel(
    navigator = FeatureFlagsNavigator(onGoBack = { goBackCount++ }),
    featureFlagRepository = featureFlagRepository,
    snackbarManager = SnackbarManager(),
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
  fun featureFlagsAreShown() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertEquals(featureFlagRepository.featureFlags.value, awaitItem().featureFlags)
    }
  }

  @Test
  fun backClickGoesBack() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(BackClick)

      assertEquals(1, goBackCount)
    }
  }
}
