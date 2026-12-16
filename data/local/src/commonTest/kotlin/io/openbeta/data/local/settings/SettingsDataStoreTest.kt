package io.openbeta.data.local.settings

import com.github.michaelbull.result.Ok
import io.openbeta.data.testfixtures.FakePreferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class SettingsDataStoreTest {

  private val settings = SettingsDataStore(FakePreferencesDataStore())

  @Test
  fun themeDoesNotEmitUntilSet() = runTest {
    assertNull(withTimeoutOrNull(1.seconds) { settings.theme.first() })
  }

  @Test
  fun setThemeUpdatesFlow() = runTest {
    assertEquals(Ok(Unit), settings.setTheme("dark"))
    assertEquals("dark", settings.theme.first())

    settings.setTheme("light")
    assertEquals("light", settings.theme.first())
  }
}
