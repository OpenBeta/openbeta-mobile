package io.openbeta.features.settings

import app.cash.turbine.test
import io.openbeta.data.settings.LengthUnit
import io.openbeta.data.settings.Theme
import io.openbeta.features.settings.SettingsUiAction.AreaOutlineCheckChange
import io.openbeta.features.settings.SettingsUiAction.BackClick
import io.openbeta.features.settings.SettingsUiAction.DynamicColorSchemeCheckChange
import io.openbeta.features.settings.SettingsUiAction.LengthUnitSelected
import io.openbeta.features.settings.SettingsUiAction.ThemeSelected
import io.openbeta.features.testfixtures.FakeMapSettingsRepository
import io.openbeta.features.testfixtures.FakeSettingsRepository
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
import openbeta.features.generated.resources.common_generic_error_message
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SettingsUiModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val settingsRepository = FakeSettingsRepository()
  private val mapSettingsRepository = FakeMapSettingsRepository()
  private val snackbarManager = SnackbarManager()
  private var goBackCount = 0
  private val uiModel = SettingsUiModel(
    navigator = SettingsNavigator(onGoBack = { goBackCount++ }),
    settingsRepository = settingsRepository,
    mapSettingsRepository = mapSettingsRepository,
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
  fun savedSettingsAreShown() = runTest(testDispatcher) {
    settingsRepository.theme.value = Theme.Light
    settingsRepository.dynamicColorSchemeEnabled.value = true
    settingsRepository.lengthUnit.value = LengthUnit.Imperial
    mapSettingsRepository.areaOutlineEnabled.value = false

    uiModel.uiStates().test {
      val uiState = awaitItem()

      assertEquals(Theme.Light, uiState.theme)
      assertTrue(uiState.dynamicColorSchemeEnabled)
      assertEquals(LengthUnit.Imperial, uiState.lengthUnit)
      assertFalse(uiState.areaOutlineEnabled)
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
  fun themeSelectedSavesTheme() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(ThemeSelected(Theme.Dark))

      assertEquals(Theme.Dark, awaitItem().theme)
      assertEquals(Theme.Dark, settingsRepository.theme.value)
    }
  }

  @Test
  fun dynamicColorSchemeCheckChangeSavesDynamicColorScheme() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(DynamicColorSchemeCheckChange(enabled = true))

      assertTrue(awaitItem().dynamicColorSchemeEnabled)
      assertTrue(settingsRepository.dynamicColorSchemeEnabled.value)
    }
  }

  @Test
  fun lengthUnitSelectedSavesLengthUnit() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(LengthUnitSelected(LengthUnit.Imperial))

      assertEquals(LengthUnit.Imperial, awaitItem().lengthUnit)
      assertEquals(LengthUnit.Imperial, settingsRepository.lengthUnit.value)
    }
  }

  @Test
  fun lengthUnitSaveErrorShowsSnackbar() = runTest(testDispatcher) {
    settingsRepository.writeError = Error.DbError.WriteError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(LengthUnitSelected(LengthUnit.Imperial))

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
      expectNoEvents()
    }
  }

  @Test
  fun themeSaveErrorShowsSnackbar() = runTest(testDispatcher) {
    settingsRepository.writeError = Error.DbError.WriteError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(ThemeSelected(Theme.Dark))

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
      expectNoEvents()
    }
  }

  @Test
  fun dynamicColorSchemeSaveErrorShowsSnackbar() = runTest(testDispatcher) {
    settingsRepository.writeError = Error.DbError.WriteError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(DynamicColorSchemeCheckChange(enabled = true))

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
      expectNoEvents()
    }
  }

  @Test
  fun areaOutlineCheckChangeSavesAreaOutline() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(AreaOutlineCheckChange(enabled = false))

      assertFalse(awaitItem().areaOutlineEnabled)
      assertFalse(mapSettingsRepository.areaOutlineEnabled.value)
    }
  }

  @Test
  fun areaOutlineSaveErrorShowsSnackbar() = runTest(testDispatcher) {
    mapSettingsRepository.writeError = Error.DbError.WriteError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(AreaOutlineCheckChange(enabled = false))

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
      expectNoEvents()
    }
  }
}
