package io.openbeta.data.search

import app.cash.turbine.test
import io.openbeta.data.testfixtures.local.FakeSearchHistoryDataSource
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultSearchHistoryRepositoryTest {

  private val dataSource = FakeSearchHistoryDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultSearchHistoryRepository(
    dataSource = dataSource,
    coroutineContext = testDispatcher,
  )

  @Test
  fun searchHistoryFollowsAddedQueries() = runTest(testDispatcher) {
    repository.searchHistory.test {
      assertEquals(emptyList(), awaitItem())

      repository.addSearchQuery("red rocks")
      assertEquals(listOf("red rocks"), awaitItem())

      repository.addSearchQuery("yosemite")
      assertEquals(listOf("yosemite", "red rocks"), awaitItem())
    }
  }

  @Test
  fun queriesAreTrimmed() = runTest(testDispatcher) {
    repository.searchHistory.test {
      assertEquals(emptyList(), awaitItem())

      repository.addSearchQuery(" red rocks ")
      assertEquals(listOf("red rocks"), awaitItem())
    }
  }

  @Test
  fun blankQueriesAreIgnored() = runTest(testDispatcher) {
    repository.searchHistory.test {
      assertEquals(emptyList(), awaitItem())

      repository.addSearchQuery("")
      repository.addSearchQuery("   ")
      expectNoEvents()
    }
  }
}
