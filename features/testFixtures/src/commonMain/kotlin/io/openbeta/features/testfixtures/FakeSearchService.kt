package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.search.SearchResults
import io.openbeta.data.search.SearchService
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr

/**
 * [SearchService] that returns [results] for every query.
 */
class FakeSearchService(
  private val results: SearchResults,
) : SearchService {

  /**
   * Error returned by every search while set.
   */
  var error: Error? = null

  override suspend fun search(query: String): ErrorOr<SearchResults> = error?.let { Err(it) } ?: Ok(results)
}
