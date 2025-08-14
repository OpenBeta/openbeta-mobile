package io.openbeta.data.remote.area

import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.BulkAreaQuery
import io.openbeta.util.common.result.Result

interface AreaRemoteDataSource {

  suspend fun getArea(id: String): Result<AreaQuery.Area>

  suspend fun downloadArea(
    id: String,
    ancestors: List<String>,
  ): Result<BulkAreaQuery.BulkArea>
}
