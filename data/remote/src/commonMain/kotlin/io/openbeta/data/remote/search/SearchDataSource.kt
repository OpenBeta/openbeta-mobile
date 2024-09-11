package io.openbeta.data.remote.search

import io.openbeta.util.common.result.Result

interface SearchDataSource {

  suspend fun searchForAreas(query: String): Result<List<AreaSearchResult>>

  suspend fun searchForClimbs(query: String): Result<List<ClimbSearchResult>>
}
