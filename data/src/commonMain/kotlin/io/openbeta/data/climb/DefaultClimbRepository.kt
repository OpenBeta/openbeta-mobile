package io.openbeta.data.climb

import io.openbeta.data.local.climb.ClimbLocalDataSource
import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.climb.ClimbRemoteDataSource
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.combineIgnoringResult
import io.openbeta.util.common.result.flatMap
import io.openbeta.util.common.result.map
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultClimbRepository(
  private val remoteDataSource: ClimbRemoteDataSource,
  private val localDataSource: ClimbLocalDataSource,
  private val coroutineContext: CoroutineContext,
) : ClimbRepository {

  override suspend fun getClimb(id: String) = withContext(coroutineContext) {
    remoteDataSource.getClimb(id)
      .map { it.toDomainModel() }
  }

  override suspend fun downloadClimb(id: String) = withContext(coroutineContext) {
    remoteDataSource.getClimb(id)
      .flatMap { persistClimb(it) }
  }

  override suspend fun downloadClimbs(ids: List<String>) = coroutineScope {
    ids.map {
      async(coroutineContext) { downloadClimb(it) }
    }.awaitAll()

    // With so many api requests, it's unreliable if we return Result.failure if any fail.
    // This can be fixed when the server supports batched requests for climbs.
    return@coroutineScope Result.success(Unit)
  }

  private suspend fun persistClimb(climb: ClimbQuery.Climb): Result<Unit> {
    val pitches = climb.pitches.toLocalModels(climb.uuid)

    return localDataSource.putClimb(climb.toLocalModel())
      .combineIgnoringResult(localDataSource.putPitches(pitches))
  }
}
