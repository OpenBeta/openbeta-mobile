package io.openbeta.data.remote.tick

import io.openbeta.util.common.result.Result

interface TickRemoteDataSource {

  suspend fun addTick(tick: Tick): Result<Unit>
}
