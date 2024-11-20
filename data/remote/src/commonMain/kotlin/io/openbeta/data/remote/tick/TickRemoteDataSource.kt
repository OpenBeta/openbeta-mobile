package io.openbeta.data.remote.tick

import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.util.common.result.Result

interface TickRemoteDataSource {

  suspend fun addTick(tick: TickFragment): Result<Unit>

  suspend fun getTicksForUser(userId: String): Result<List<TickFragment>>
}
