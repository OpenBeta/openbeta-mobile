package io.openbeta.data.tick

import io.openbeta.util.common.result.Result

interface TickRepository {

  suspend fun addTick(tickUpdate: TickUpdate): Result<Unit>

  suspend fun updateTick(tickUpdate: TickUpdate): Result<Unit>

  suspend fun getTicksForUser(userId: String): Result<List<Tick>>

  suspend fun getTicksForClimb(climbId: String): Result<List<Tick>>
}
