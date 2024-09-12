package io.openbeta.data.remote.climb

import io.openbeta.data.remote.ClimbQuery
import io.openbeta.util.common.result.Result

interface ClimbRemoteDataSource {

  suspend fun getClimb(id: String): Result<ClimbQuery.Climb>
}
