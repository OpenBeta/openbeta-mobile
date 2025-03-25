package io.openbeta.data.area

import io.openbeta.util.common.result.Result

interface AreaRepository {

  suspend fun getArea(id: String): Result<Area>

  suspend fun downloadArea(ancestors: List<String>): Result<Unit>
}
