package io.openbeta.data.testfixtures.remote

import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.search.AreaSearchResult
import io.openbeta.data.remote.search.ClimbSearchResult
import io.openbeta.data.remote.search.SearchDataSource
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.delay
import kotlin.time.Duration

/**
 * [SearchDataSource] that returns the same results for every query.
 */
class FakeSearchDataSource : SearchDataSource {

  /**
   * Result of every area search.
   */
  var areaResults: ErrorOr<List<AreaSearchResult>> = Ok(emptyList())

  /**
   * Result of every climb search.
   */
  var climbResults: ErrorOr<List<ClimbSearchResult>> = Ok(emptyList())

  /**
   * Every query searched for.
   */
  val queries = mutableListOf<String>()

  /**
   * How long each search takes.
   */
  var searchDuration: Duration = Duration.ZERO

  override suspend fun searchForAreas(query: String): ErrorOr<List<AreaSearchResult>> {
    queries += query
    delay(searchDuration)
    return areaResults
  }

  override suspend fun searchForClimbs(query: String): ErrorOr<List<ClimbSearchResult>> {
    queries += query
    delay(searchDuration)
    return climbResults
  }
}
