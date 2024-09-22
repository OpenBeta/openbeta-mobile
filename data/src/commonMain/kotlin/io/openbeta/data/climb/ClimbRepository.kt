package io.openbeta.data.climb

import io.openbeta.util.common.result.Result

interface ClimbRepository {

  suspend fun getClimb(id: String): Result<Climb>

  suspend fun downloadClimb(id: String): Result<Unit>

  suspend fun downloadClimbs(ids: List<String>): Result<Unit>
}
