package io.openbeta.data.search

import kotlinx.coroutines.flow.StateFlow

/**
 * Repository for recent search queries.
 */
interface SearchHistoryRepository {

  /**
   * Recent search queries, most recent first.
   */
  val searchHistory: StateFlow<List<String>>

  /**
   * Adds [query] to the top of the search history, or moves it there if it is already in the history.
   */
  suspend fun addSearchQuery(query: String)
}
