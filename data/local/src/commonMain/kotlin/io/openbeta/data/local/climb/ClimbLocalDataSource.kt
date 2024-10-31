package io.openbeta.data.local.climb

import io.openbeta.util.common.result.Result

interface ClimbLocalDataSource {

  suspend fun getClimb(id: String): Result<ClimbWithPitchesAndImages>

  suspend fun putClimb(climb: Climb): Result<Unit>

  suspend fun putClimbs(climbs: List<Climb>): Result<Unit>

  suspend fun putPitches(pitches: List<Pitch>): Result<Unit>
}
