package io.openbeta.data.area

import io.openbeta.data.climb.ClimbRepository
import io.openbeta.data.local.area.AreaLocalDataSource
import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.flatMap
import io.openbeta.util.common.result.map
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultAreaRepository(
  private val localDataSource: AreaLocalDataSource,
  private val remoteDataSource: AreaRemoteDataSource,
  private val climbRepository: ClimbRepository,
  private val coroutineContext: CoroutineContext,
) : AreaRepository {

  override suspend fun getArea(id: String) = withContext(coroutineContext) {
    remoteDataSource.getArea(id)
      .map { it.toDomainModel() }
  }

  override suspend fun downloadArea(id: String): Result<Unit> = withContext(coroutineContext) {
    remoteDataSource.getArea(id)
      .flatMap { area ->
        val result = persistArea(area)
        if (result.isFailure) return@flatMap result

        downloadChildAreas(area)
      }
  }

  private suspend fun downloadChildAreas(area: AreaQuery.Area): Result<Unit> = coroutineScope {
    val childIds = area.children?.mapNotNull { it?.uuid } ?: emptyList()
    val results = childIds.map { id ->
      async { downloadArea(id) }
    }.awaitAll()

    return@coroutineScope results.firstOrNull { it.isFailure } ?: Result.success(Unit)
  }

  private suspend fun persistArea(area: AreaQuery.Area): Result<Unit> {
    val result = localDataSource.putArea(area.toLocalModel())
    if (result.isFailure) return result

    val climbIds = area.climbs?.mapNotNull { it?.uuid } ?: emptyList()
    return climbRepository.downloadClimbs(climbIds)
  }
}
