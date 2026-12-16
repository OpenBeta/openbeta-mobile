package io.openbeta.data.local.search

import androidx.datastore.core.IOException
import app.cash.turbine.test
import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import io.openbeta.data.testfixtures.FakePreferencesDataStore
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
  fun searchHistoryIsNewestFirstWithoutDuplicates() = runTest {
    searchHistory.searchHistory().test {
      assertEquals(emptyList(), awaitItem())

      searchHistory.addSearchQuery("red rocks")
      assertEquals(listOf("red rocks"), awaitItem())

      searchHistory.addSearchQuery("yosemite")
      assertEquals(listOf("yosemite", "red rocks"), awaitItem())

      searchHistory.addSearchQuery("red rocks")
      assertEquals(listOf("red rocks", "yosemite"), awaitItem())
    }
  }

  @Test
  fun searchHistoryKeepsFiveMostRecentQueries() = runTest {
    searchHistory.searchHistory().test {
      assertEquals(emptyList(), awaitItem())

      (1..7).forEach { searchHistory.addSearchQuery("query $it") }

      skipItems(6)
      assertEquals(
        listOf("query 7", "query 6", "query 5", "query 4", "query 3"),
        awaitItem(),
      )
    }
  }

  @Test
  fun writeErrorIsIgnored() = runTest {
    searchHistory.searchHistory().test {
      assertEquals(emptyList(), awaitItem())

      searchHistory.addSearchQuery("red rocks")
      assertEquals(listOf("red rocks"), awaitItem())

      dataStore.writeError = IOException("disk full")
      searchHistory.addSearchQuery("yosemite")
      expectNoEvents()
    }
  }
}
