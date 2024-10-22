package io.openbeta.data.local.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.openbeta.util.common.platform.Platform
import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.mapNotNull

internal class SettingsDataStore(
  private val dataStore: DataStore<Preferences>,
) : SettingsDataSource {

  private val themeKey = stringPreferencesKey("theme")
  private val dynamicColorSchemeKey = booleanPreferencesKey("dynamic-color-scheme")

  override val theme = dataStore.data
    .mapNotNull { it[themeKey] }
  override val dynamicColorSchemeEnabled = dataStore.data
    .mapNotNull { it[dynamicColorSchemeKey] }

  override suspend fun setTheme(theme: String): Result<Unit> {
    dataStore.edit {
      it[themeKey] = theme
    }
    return Result.success(Unit)
  }

  override suspend fun setDynamicColorSchemeEnabled(enabled: Boolean): Result<Unit> {
    check(Platform.dynamicColorSchemeSupported) { "Dynamic color scheme is not supported!" }
    dataStore.edit {
      it[dynamicColorSchemeKey] = enabled
    }
    return Result.success(Unit)
  }
}
