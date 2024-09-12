package io.openbeta.data.climb

import io.openbeta.util.common.result.Result

interface ClimbRepository {

  suspend fun getClimb(id: String): Result<Climb>
}
