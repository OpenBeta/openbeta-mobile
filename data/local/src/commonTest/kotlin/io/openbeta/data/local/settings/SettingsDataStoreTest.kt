package io.openbeta.data.local.settings

import app.cash.turbine.test
import com.github.michaelbull.result.Ok
import io.openbeta.data.testfixtures.FakePreferencesDataStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsDataStoreTest {

  private val settings = SettingsDataStore(FakePreferencesDataStore())

  @Test
  fun themeEmitsOnlyOnceSet() = runTest {
    settings.theme.test {
      expectNoEvents()

      assertEquals(Ok(Unit), settings.setTheme("dark"))
      assertEquals("dark", awaitItem())

      settings.setTheme("light")
      assertEquals("light", awaitItem())
    }
  }

  @Test
  fun lengthUnitEmitsOnlyOnceSet() = runTest {
    settings.lengthUnit.test {
      expectNoEvents()

      assertEquals(Ok(Unit), settings.setLengthUnit("imperial"))
      assertEquals("imperial", awaitItem())
    }
  }
}
