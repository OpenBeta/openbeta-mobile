package io.openbeta.data.local.featureflag

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.map

internal class FeatureFlagDataStore(
  private val dataStore: DataStore<Preferences>,
) : FeatureFlagDataSource {

  private val featureFlagsUnlockedKey = booleanPreferencesKey("feature-flags-unlocked")

  override val featureFlagsUnlocked = dataStore.data
    .map { it[featureFlagsUnlockedKey] ?: false }

  override fun featureFlags(names: List<String>) = dataStore.data
    .map { preferences ->
      names.mapNotNull { name ->
        preferences[booleanPreferencesKey(name)]?.let { enabled -> name to enabled }
      }.toMap()
    }

  override suspend fun enable(name: String) = setEnabled(
    name = name,
    enabled = true,
  )

  override suspend fun disable(name: String) = setEnabled(
    name = name,
    enabled = false,
  )

  override suspend fun unlockFeatureFlags(): ErrorOr<Unit> {
    dataStore.edit {
      it[featureFlagsUnlockedKey] = true
    }
    return Ok(Unit)
  }

  private suspend fun setEnabled(
    name: String,
    enabled: Boolean,
  ): ErrorOr<Unit> {
    dataStore.edit {
      it[booleanPreferencesKey(name)] = enabled
    }
    return Ok(Unit)
  }
}
