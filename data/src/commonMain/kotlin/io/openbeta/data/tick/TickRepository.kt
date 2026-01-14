package io.openbeta.data.tick

import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface TickRepository {

  suspend fun addTick(tickUpdate: TickUpdate): Result<Unit>

  suspend fun updateTick(tickUpdate: TickUpdate): Result<Unit>

  fun getTicksForUser(userId: String): Flow<Result<List<Tick>>>

  suspend fun getTicksForClimb(climbId: String): Result<List<Tick>>
}
