package io.openbeta.data.settings

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.testfixtures.local.FakeSettingsDataSource
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okio.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DefaultSettingsRepositoryTest {

  private val dataSource = FakeSettingsDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultSettingsRepository(
    dataSource = dataSource,
    coroutineContext = testDispatcher,
    dynamicColorSchemeSupported = true,
  )
  private val repositoryWithoutDynamicColor = DefaultSettingsRepository(
    dataSource = dataSource,
    coroutineContext = testDispatcher,
    dynamicColorSchemeSupported = false,
  )

  @Test
  fun themeFollowsSavedTheme() = runTest(testDispatcher) {
    repository.theme.test {
      assertEquals(Theme.System, awaitItem())

      assertEquals(Ok(Unit), repository.setTheme(Theme.Dark))
      assertEquals(Theme.Dark, awaitItem())

      dataSource.setTheme(Theme.Light.name)
      assertEquals(Theme.Light, awaitItem())
    }
  }

  @Test
  fun setThemeWriteErrorReturnsWriteError() = runTest(testDispatcher) {
    repository.theme.test {
      assertEquals(Theme.System, awaitItem())

      dataSource.writeError = IOException("disk full")
      assertEquals(Err(Error.DbError.WriteError), repository.setTheme(Theme.Dark))
      expectNoEvents()
    }
  }

  @Test
  fun dynamicColorSchemeIsSavedWhenSupported() = runTest(testDispatcher) {
    repository.dynamicColorSchemeEnabled.test {
      assertEquals(false, awaitItem())

      assertEquals(Ok(Unit), repository.setDynamicColorSchemeEnabled(true))
      assertEquals(true, awaitItem())
    }
  }

  @Test
  fun dynamicColorSchemeCannotBeSetWhenUnsupported() = runTest(testDispatcher) {
    assertFailsWith<IllegalStateException> {
      repositoryWithoutDynamicColor.setDynamicColorSchemeEnabled(true)
    }
  }

  @Test
  fun dynamicColorSchemeFollowsSavedValue() = runTest(testDispatcher) {
    repository.dynamicColorSchemeEnabled.test {
      assertEquals(false, awaitItem())

      dataSource.setDynamicColorSchemeEnabled(true)
      assertEquals(true, awaitItem())
    }
  }

  @Test
  fun lengthUnitFollowsSavedLengthUnit() = runTest(testDispatcher) {
    repository.lengthUnit.test {
      assertEquals(LengthUnit.Metric, awaitItem())

      assertEquals(Ok(Unit), repository.setLengthUnit(LengthUnit.Imperial))
      assertEquals(LengthUnit.Imperial, awaitItem())

      dataSource.setLengthUnit(LengthUnit.Metric.name)
      assertEquals(LengthUnit.Metric, awaitItem())
    }
  }

  @Test
  fun setLengthUnitWriteErrorReturnsWriteError() = runTest(testDispatcher) {
    repository.lengthUnit.test {
      assertEquals(LengthUnit.Metric, awaitItem())

      dataSource.writeError = IOException("disk full")
      assertEquals(Err(Error.DbError.WriteError), repository.setLengthUnit(LengthUnit.Imperial))
      expectNoEvents()
    }
  }
}
