package io.openbeta.data.search

import io.openbeta.util.common.result.Result

/**
 * Service for searching for areas and climbs.
 */
interface SearchService {

  /**
   * Searches for areas and climbs that match the given [query].
   */
  suspend fun search(query: String): Result<SearchResults>
}
