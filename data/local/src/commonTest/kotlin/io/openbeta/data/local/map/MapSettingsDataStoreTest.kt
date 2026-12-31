package io.openbeta.data.local.map

import app.cash.turbine.test
import com.github.michaelbull.result.Ok
import io.openbeta.data.testfixtures.FakePreferencesDataStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class MapSettingsDataStoreTest {

  private val mapSettings = MapSettingsDataStore(FakePreferencesDataStore())

  @Test
  fun satelliteEnabledEmitsOnlyOnceSet() = runTest {
    mapSettings.satelliteEnabled.test {
      expectNoEvents()

      assertEquals(Ok(Unit), mapSettings.setSatelliteEnabled(true))
      assertEquals(true, awaitItem())

      mapSettings.setSatelliteEnabled(false)
      assertEquals(false, awaitItem())
    }
  }

  @Test
  fun areaOutlineEnabledEmitsOnlyOnceSet() = runTest {
    mapSettings.areaOutlineEnabled.test {
      expectNoEvents()

      assertEquals(Ok(Unit), mapSettings.setAreaOutlineEnabled(false))
      assertEquals(false, awaitItem())

      mapSettings.setAreaOutlineEnabled(true)
      assertEquals(true, awaitItem())
    }
  }
}
