package io.openbeta.data.local.featureflag

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import app.cash.turbine.test
import com.github.michaelbull.result.Ok
import io.openbeta.data.testfixtures.FakePreferencesDataStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class FeatureFlagDataStoreTest {

  private val featureFlags = FeatureFlagDataStore(
    FakePreferencesDataStore(preferencesOf(booleanPreferencesKey("RemovedFeature") to true)),
  )

  @Test
  fun featureFlagsEmitsOnlyRequestedSavedFeatureFlags() = runTest {
    featureFlags.featureFlags(listOf("AreaDownload")).test {
      assertEquals(emptyMap(), awaitItem())

      assertEquals(Ok(Unit), featureFlags.enable("AreaDownload"))
      assertEquals(mapOf("AreaDownload" to true), awaitItem())

      assertEquals(Ok(Unit), featureFlags.disable("AreaDownload"))
      assertEquals(mapOf("AreaDownload" to false), awaitItem())
    }
  }

  @Test
  fun featureFlagsUnlockedFollowsUnlock() = runTest {
    featureFlags.featureFlagsUnlocked.test {
      assertEquals(false, awaitItem())

      assertEquals(Ok(Unit), featureFlags.unlockFeatureFlags())
      assertEquals(true, awaitItem())
    }
  }
}
