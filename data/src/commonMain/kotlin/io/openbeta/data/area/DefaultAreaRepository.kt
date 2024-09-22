package io.openbeta.data.area

import io.openbeta.data.climb.ClimbRepository
import io.openbeta.data.local.area.AreaLocalDataSource
import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.combineIgnoringResult
import io.openbeta.util.common.result.flatMap
import io.openbeta.util.common.result.map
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

  override suspend fun downloadArea(id: String) = withContext(coroutineContext) {
    remoteDataSource.getArea(id)
      .flatMap { persistArea(it) }
  }

  private suspend fun persistArea(area: AreaQuery.Area): Result<Unit> {
    val climbIds = area.climbs?.mapNotNull { it?.uuid } ?: emptyList()

    return localDataSource.putArea(area.toLocalModel())
      .combineIgnoringResult(climbRepository.downloadClimbs(climbIds))
  }
}
