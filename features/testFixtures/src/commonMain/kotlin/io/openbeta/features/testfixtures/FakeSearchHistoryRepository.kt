package io.openbeta.features.testfixtures

import io.openbeta.data.search.SearchHistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * In-memory [SearchHistoryRepository] that starts with [initialSearchHistory].
 */
class FakeSearchHistoryRepository(
  initialSearchHistory: List<String> = emptyList(),
) : SearchHistoryRepository {

  override val searchHistory = MutableStateFlow(initialSearchHistory)

  override suspend fun addSearchQuery(query: String) {
    searchHistory.value += query
  }
}
