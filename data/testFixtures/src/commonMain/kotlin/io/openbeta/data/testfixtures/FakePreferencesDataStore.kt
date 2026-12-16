package io.openbeta.data.testfixtures

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * In-memory [DataStore] of [Preferences] starting with [initial].
 */
class FakePreferencesDataStore(initial: Preferences = emptyPreferences()) : DataStore<Preferences> {

  private val preferences = MutableStateFlow(initial)

  /**
   * Error thrown by every write while set.
   */
  var writeError: IOException? = null

  override val data: StateFlow<Preferences> = preferences

  override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
    writeError?.let { throw it }
    return transform(preferences.value).also { preferences.value = it }
  }
}
