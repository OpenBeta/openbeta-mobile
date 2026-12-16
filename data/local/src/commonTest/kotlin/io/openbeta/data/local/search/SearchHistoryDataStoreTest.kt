package io.openbeta.data.local.search

import androidx.datastore.core.IOException
import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import io.openbeta.data.testfixtures.FakePreferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchHistoryDataStoreTest {

  private val dataStore = FakePreferencesDataStore()
  private val searchHistory = SearchHistoryDataStore(dataStore)

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun searchHistoryIsEmptyByDefault() = runTest {
    assertEquals(emptyList(), searchHistory.searchHistory().first())
  }

  @Test
  fun searchHistoryIsNewestFirst() = runTest {
    searchHistory.addSearchQuery("red rocks")
    searchHistory.addSearchQuery("yosemite")

    assertEquals(listOf("yosemite", "red rocks"), searchHistory.searchHistory().first())
  }

  @Test
  fun addingExistingQueryMovesItToTop() = runTest {
    searchHistory.addSearchQuery("red rocks")
    searchHistory.addSearchQuery("yosemite")
    searchHistory.addSearchQuery("red rocks")

    assertEquals(listOf("red rocks", "yosemite"), searchHistory.searchHistory().first())
  }

  @Test
  fun searchHistoryKeepsFiveMostRecentQueries() = runTest {
    (1..7).forEach { searchHistory.addSearchQuery("query $it") }

    assertEquals(
      listOf("query 7", "query 6", "query 5", "query 4", "query 3"),
      searchHistory.searchHistory().first(),
    )
  }

  @Test
  fun writeErrorIsIgnored() = runTest {
    searchHistory.addSearchQuery("red rocks")
    dataStore.writeError = IOException("disk full")

    searchHistory.addSearchQuery("yosemite")

    assertEquals(listOf("red rocks"), searchHistory.searchHistory().first())
  }
}
