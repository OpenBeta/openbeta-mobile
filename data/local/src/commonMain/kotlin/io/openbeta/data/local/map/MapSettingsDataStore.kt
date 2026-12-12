package io.openbeta.data.local.map

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.mapNotNull

internal class MapSettingsDataStore(
  private val dataStore: DataStore<Preferences>,
) : MapSettingsDataSource {

  private val satelliteEnabledKey = booleanPreferencesKey("satellite-enabled")

  override val satelliteEnabled = dataStore.data
    .mapNotNull { it[satelliteEnabledKey] }

  override suspend fun setSatelliteEnabled(enabled: Boolean): ErrorOr<Unit> {
    dataStore.edit {
      it[satelliteEnabledKey] = enabled
    }
    return Ok(Unit)
  }
}
