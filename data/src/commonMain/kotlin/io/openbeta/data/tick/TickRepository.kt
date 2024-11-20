package io.openbeta.data.tick

import io.openbeta.util.common.result.Result

interface TickRepository {

  suspend fun addTick(tick: Tick): Result<Unit>

  suspend fun getTicksForUser(userId: String): Result<List<Tick>>
}
