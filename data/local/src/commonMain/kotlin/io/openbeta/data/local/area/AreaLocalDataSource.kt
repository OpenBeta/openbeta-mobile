package io.openbeta.data.local.area

import io.openbeta.util.common.result.Result

interface AreaLocalDataSource {

  suspend fun getArea(id: String): Result<AreaWithClimbsAndChildren>

  suspend fun putArea(area: Area): Result<Unit>
}
