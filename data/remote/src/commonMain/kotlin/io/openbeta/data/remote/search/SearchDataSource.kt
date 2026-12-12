package io.openbeta.data.remote.search

import io.openbeta.util.common.result.ErrorOr

interface SearchDataSource {

  suspend fun searchForAreas(query: String): ErrorOr<List<AreaSearchResult>>

  suspend fun searchForClimbs(query: String): ErrorOr<List<ClimbSearchResult>>
}
