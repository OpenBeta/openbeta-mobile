package io.openbeta.data.remote.search

import io.openbeta.util.common.result.ErrorOr

/**
 * Remote source for searching areas and climbs.
 */
interface SearchDataSource {

  /**
   * @return the areas that match [query].
   */
  suspend fun searchForAreas(query: String): ErrorOr<List<AreaSearchResult>>

  /**
   * @return the climbs that match [query].
   */
  suspend fun searchForClimbs(query: String): ErrorOr<List<ClimbSearchResult>>
}
