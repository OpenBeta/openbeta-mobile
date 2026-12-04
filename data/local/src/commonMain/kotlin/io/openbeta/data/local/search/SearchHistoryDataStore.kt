package io.openbeta.data.local.search

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.openbeta.util.common.log.log
import kotlinx.coroutines.flow.map

private const val MAX_HISTORY_LENGTH = 5

internal class SearchHistoryDataStore(
  private val dataStore: DataStore<Preferences>,
) : SearchHistoryDataSource {

  private val searchHistoryKey = stringPreferencesKey("search-history")

  override fun searchHistory() = dataStore.data.map { preferences ->
    preferences[searchHistoryKey]
      ?.split(",")
      ?.reversed()
      .orEmpty()
  }

  override suspend fun addSearchQuery(query: String) = try {
    writeSearchQueryToPreferences(query)
  } catch (e: IOException) {
    /*
     * Datastore can throw an IOException while editing, but since search history is not all that important, we can
     * catch and log the exception without surfacing to the user.
     */
    log.e(e) { "error writing search query $query to preferences" }
  }

  private suspend fun writeSearchQueryToPreferences(query: String) {
    dataStore.edit { preferences ->
      val currentHistory = preferences[searchHistoryKey]
        ?.split(",")
        .orEmpty()
        .toMutableList()

      // Move query to top of list if it already exists
      currentHistory.remove(query)
      currentHistory.add(query)

      preferences[searchHistoryKey] = currentHistory
        .takeLast(MAX_HISTORY_LENGTH)
        .joinToString(",")
    }
  }
}
