package io.openbeta.data.search

import io.openbeta.util.common.result.ErrorOr

/**
 * Service for searching for areas and climbs.
 */
interface SearchService {

  /**
   * Searches for areas and climbs that match the given [query].
   *
   * @return an [ErrorOr] with the matching areas and climbs.
   */
  suspend fun search(query: String): ErrorOr<SearchResults>
}
