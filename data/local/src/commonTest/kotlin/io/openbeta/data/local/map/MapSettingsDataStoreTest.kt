package io.openbeta.data.local.map

import com.github.michaelbull.result.Ok
import io.openbeta.data.testfixtures.FakePreferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class MapSettingsDataStoreTest {

  private val mapSettings = MapSettingsDataStore(FakePreferencesDataStore())

  @Test
  fun satelliteEnabledDoesNotEmitUntilSet() = runTest {
    assertNull(withTimeoutOrNull(1.seconds) { mapSettings.satelliteEnabled.first() })
  }

  @Test
  fun setSatelliteEnabledUpdatesFlow() = runTest {
    assertEquals(Ok(Unit), mapSettings.setSatelliteEnabled(true))
    assertEquals(true, mapSettings.satelliteEnabled.first())

    mapSettings.setSatelliteEnabled(false)
    assertEquals(false, mapSettings.satelliteEnabled.first())
  }
}
