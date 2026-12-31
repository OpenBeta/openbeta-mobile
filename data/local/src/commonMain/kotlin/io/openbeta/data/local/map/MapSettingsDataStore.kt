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
  private val areaOutlineEnabledKey = booleanPreferencesKey("area-outline-enabled")

  override val satelliteEnabled = dataStore.data
    .mapNotNull { it[satelliteEnabledKey] }

  override val areaOutlineEnabled = dataStore.data
    .mapNotNull { it[areaOutlineEnabledKey] }

  override suspend fun setSatelliteEnabled(enabled: Boolean): ErrorOr<Unit> {
    dataStore.edit {
      it[satelliteEnabledKey] = enabled
    }
    return Ok(Unit)
  }

  override suspend fun setAreaOutlineEnabled(enabled: Boolean): ErrorOr<Unit> {
    dataStore.edit {
      it[areaOutlineEnabledKey] = enabled
    }
    return Ok(Unit)
  }
}
