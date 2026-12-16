package io.openbeta.data.testfixtures.local

import io.openbeta.data.local.search.SearchHistoryDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory [SearchHistoryDataSource] that keeps every query, newest first.
 */
class FakeSearchHistoryDataSource : SearchHistoryDataSource {

  private val queries = MutableStateFlow(emptyList<String>())

  override fun searchHistory() = queries.asStateFlow()

  override suspend fun addSearchQuery(query: String) {
    queries.value = listOf(query) + queries.value
  }
}
