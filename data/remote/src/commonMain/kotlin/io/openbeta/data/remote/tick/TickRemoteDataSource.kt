package io.openbeta.data.remote.tick

import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.UpdateTickMutation
import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow

interface TickRemoteDataSource {

  suspend fun addTick(tick: AddTickMutation): Result<Unit>

  suspend fun updateTick(tickUpdate: UpdateTickMutation): Result<Unit>

  fun getTicksForUser(userId: String): Flow<Result<List<TickFragment>>>

  suspend fun getTicksForClimb(climbId: String): Result<List<TickFragment>>
}
